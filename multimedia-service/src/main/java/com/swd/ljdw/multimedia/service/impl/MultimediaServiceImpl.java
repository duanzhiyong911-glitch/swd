package com.swd.ljdw.multimedia.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.general.RemoteMinioServiceFeign;
import com.swd.ljdw.api.pojo.device.RemoteAttachmentReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceUploadDto;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.config.FilePathConfig;
import com.swd.ljdw.multimedia.config.dataSource.CoreDataSourceConfig;
import com.swd.ljdw.multimedia.config.dataSource.ShardingDataSourceConfig;
import com.swd.ljdw.multimedia.config.MinioConfig;
import com.swd.ljdw.multimedia.constant.MultimediaConstant;
import com.swd.ljdw.multimedia.constant.TerControlConstant;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.enums.MultimediaEnum;
import com.swd.ljdw.multimedia.mapper.core.AttachmentBatchMapper;
import com.swd.ljdw.multimedia.mapper.core.AttachmentDao;
import com.swd.ljdw.multimedia.mapper.sharding.VoiceDao;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.MultimediaService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.mq.MQProducerService;
import com.swd.ljdw.multimedia.util.AliOSSUtil;
import com.swd.ljdw.multimedia.util.FileUtil;
import com.swd.ljdw.multimedia.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.StringJoiner;

import static com.swd.ljdw.multimedia.constant.AttachmentTypeConstant.CAPTURE_TYPE;

/**
 * @author ljy
 */
@Service("multimediaService")
@Slf4j
public class MultimediaServiceImpl implements MultimediaService {

    @Autowired
    private VoiceDao voiceDao;
    @Autowired
    private RedisService redisService;
    @Autowired
    private FilePathConfig filePathConfig;

    @Override
    public void insert(Voice voice) {
        voiceDao.insert(voice);
    }

    @Autowired
    private MQProducerService mQProducer;

    @Autowired
    private AttachmentBatchMapper attachmentBatchDao;

    @Autowired
    private AttachmentDao attachmentDao;

    @Autowired
    private CarService carService;

    @Autowired
    private RemoteMinioServiceFeign remoteMinioServiceFeign;
    @Autowired
    private MinioConfig minioConfig;


    @Override
    @Transactional(value = CoreDataSourceConfig.TRANSACTION_MANAGER, rollbackFor = Exception.class)
    public void gatewayMultimediaInsert(Multimedia multimedia) {
        String key = RedisConstant.GATEWAY_PICTURE + multimedia.getImei() + "." + multimedia.getMultimediaId();
        String outputFileName = null;
        String url = null;
        String nowTime = DateTimeUtil.getNowTimeyyyyMMddHHmmss();
        byte[] multimediaContent = JSONObject.parseObject(redisService.get(key), byte[].class);
        if (multimediaContent == null || multimediaContent.length == 0) {
            log.warn("多媒体消息redis已过期,imei={},multimediaId=[{}]", multimedia.getImei(), multimedia.getMultimediaId());
            return;
        }
        multimedia.setMultimediaContent(multimediaContent);
        log.info("多媒体消息，imei={}", multimedia.getImei());
        if (multimedia.getMultimediaType() == MultimediaConstant.MULTIMEDIA_TYPE_PICTURE) {
            outputFileName = nowTime + "." + MultimediaEnum.getByMultimediaType(Integer.valueOf(multimedia.getMultimediaFormatEncoding()));
            url = this.savePictureByMiNio(multimediaContent, outputFileName);
        } else {
            log.warn("暂时不支持该类型多媒体数据的保存！" + "MultimediaType:" + multimedia.getMultimediaType());
            return;
        }
        //插入附件批次表
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        CarDto car = carService.getByImei(multimedia.getImei());
        String attachmentBatchId = StringUtil.getUUIDWithoutDash();
        AttachmentBatch attachmentBatch = new AttachmentBatch();
        attachmentBatch.setId(attachmentBatchId);
        attachmentBatch.setCarId(car.getCarId());
        attachmentBatch.setImei(multimedia.getImei());
        attachmentBatch.setMachineName(car.getMachineName());
        attachmentBatch.setUpdateTime(utcNowTime);
        attachmentBatch.setCreateTime(utcNowTime);
        attachmentBatch.setImgSum(1);
        attachmentBatch.setAttachmentBatchType(CAPTURE_TYPE);
        attachmentBatchDao.insert(attachmentBatch);
        //插入附件表
        Attachment attachment = new Attachment();
        String attachId = StringUtil.getUUIDWithoutDash();
        attachment.setId(attachId);
        attachment.setAttachmentBatchId(attachmentBatchId);
        attachment.setPictureName(outputFileName);
        attachment.setLon(multimedia.getPosition().getLon());
        attachment.setLat(multimedia.getPosition().getLat());
        attachment.setUrl(url);
        attachment.setUpdateTime(utcNowTime);
        attachment.setCreateTime(utcNowTime);
        attachmentDao.insert(attachment);
        //更新指令历史表
        RemoteAttachmentReqDto remoteAttachmentReqDto = new RemoteAttachmentReqDto();
        remoteAttachmentReqDto.setSerNO(multimedia.getSerialNo());
        remoteAttachmentReqDto.setState(MultimediaConstant.ORDER_LOG_STATE_SUCCESS);
        remoteAttachmentReqDto.setRespTime(DateTimeUtil.StringToDateTime(utcNowTime));
        remoteAttachmentReqDto.setAttachmentBatchId(attachmentBatchId);
        carService.updateAttachmentBatchId(remoteAttachmentReqDto);
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setImei(multimedia.getImei());
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        cmdReplyMsg.setControlRspData(JSON.toJSONString(attachment));
        log.info("发送mq:" + JSON.toJSONString(cmdReplyMsg));
        log.info("serno:" + multimedia.getSerialNo());
        mQProducer.sendCmdReplyMsg((JSONObject) JSON.toJSON(cmdReplyMsg), multimedia.getSerialNo());
        redisService.del(key);

    }

    private String savePictureByMiNio( byte[] multimediaContent, String outputFileName) {
        String date = DateTimeUtil.getNowTimeyyyyMMdd();
        String hour = DateTimeUtil.getNowTimeHour();
        String separator = System.getProperty("file.separator");
        String totalFileName= filePathConfig.getPictureOutput()+ date + separator + hour + separator + outputFileName;
        JsonResult<Boolean> res = remoteMinioServiceFeign.putObject(RemoteVoiceUploadDto.builder()
                .fileData(multimediaContent)
                .bucketName(minioConfig.getBuckName())
                .fileName(totalFileName)
                .build());
        if(!res.getData()){
            log.error("savePictureByMiNio error_{}", outputFileName);
            return null;
        }
        return remoteMinioServiceFeign.getObjectUrl(totalFileName, minioConfig.getBuckName()).getData();
    }

    private String savePicture(String outputFormat, Multimedia multimedia, byte[] multimediaContent, String outputFileName) {
        //二进制字节转成JPEG格式的文件，并保存到本地
        String date = DateTimeUtil.getNowTimeyyyyMMdd();
        String hour = DateTimeUtil.getNowTimeHour();
        String separator = System.getProperty("file.separator");
        String outputDir = filePathConfig.getPictureOutput() + date + separator + hour + separator;
        FileUtil.byteToFile(multimediaContent, outputDir, outputFileName);

        //保存到OSS文件服务系统
        StringJoiner objectName = new StringJoiner("/")
                .add(AliOSSUtil.PICTURE)
                .add(date)
                .add(hour)
                .add(outputFileName);
        String url = null;
        log.info("objectName：" + objectName);
        try {
            url = AliOSSUtil.upload(outputDir + outputFileName, objectName.toString());
            log.info("AliOSSUtil.putObject上传文件成功，图片名称:{},url:{}", outputFileName, url);
        } catch (Exception e) {
            log.error("AliOSSUtil.putObject上传文件出错,e={}", e.getMessage());
        }
        return url;
    }
}
