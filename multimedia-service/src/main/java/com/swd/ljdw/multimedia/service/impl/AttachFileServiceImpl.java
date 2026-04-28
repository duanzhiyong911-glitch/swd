package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.swd.ljdw.api.feign.general.RemoteMinioServiceFeign;
import com.swd.ljdw.api.pojo.device.RemoteAttachmentReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceUploadDto;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.translate.VideoUploadResultTranslation;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.config.FilePathConfig;
import com.swd.ljdw.multimedia.config.MinioConfig;
import com.swd.ljdw.multimedia.config.dataSource.CoreDataSourceConfig;
import com.swd.ljdw.multimedia.constant.AttachmentTypeConstant;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.pojo.video.FtpUploadMsg;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.mapper.core.AttachmentBatchMapper;
import com.swd.ljdw.multimedia.mapper.core.AttachmentDao;
import com.swd.ljdw.multimedia.mapper.core.VideoStorageMapper;
import com.swd.ljdw.multimedia.service.AttachFileService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import ws.schild.jave.info.MultimediaInfo;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/11/10
 */
@Service
@Slf4j
public class AttachFileServiceImpl implements AttachFileService {
    @Autowired
    private AttachmentBatchMapper attachmentBatchDao;
    @Autowired
    private AttachmentDao attachmentDao;
    @Autowired
    private RedisService redisService;
    @Autowired
    private FilePathConfig filePathConfig;
    @Autowired
    private CarService carService;
    @Autowired
    private RemoteMinioServiceFeign remoteMinioServiceFeign;
    @Autowired
    private MinioConfig minioConfig;
    @Autowired
    private VideoStorageMapper videoStorageMapper;

    private static final String REDIS_KEY_DELIMITER = ":";
    private static final String FILE_EXT_DELIMITER = ".";
    private static final short VIDEO_TYPE = 0x02;
    private static final String TMP_FILE_SUFFIX = "_H264";

    /**
     * 可能由于设备上传期间断线重传导致主键冲突插入失败,但不影响上传结果,第一次已经成功插入
     *
     * @param attachBatchInfoMsg
     */
    @Override
    @Transactional(value = CoreDataSourceConfig.TRANSACTION_MANAGER, rollbackFor = Exception.class)
    public void processFileBatchMsg(AttachBatchInfoMsg attachBatchInfoMsg) {
        List<AttachBatchInfoMsg.AttachFileInfo> attachFileInfoList = attachBatchInfoMsg.getAttachFileInfoList();
        if (CollectionUtils.isEmpty(attachFileInfoList)) {
            log.warn("附件信息列表为空，msg={}", JSON.toJSONString(attachBatchInfoMsg));
            return;
        }
        // 构造附件批次表记录
        String date = DateTimeUtil.getUTCNowTime();
        String attachmentBatchId = attachBatchInfoMsg.getAttachBatchId();
        AttachmentBatch attachmentBatch = new AttachmentBatch();
        attachmentBatch.setId(attachmentBatchId);
        if (Objects.nonNull(attachBatchInfoMsg.getImei())) {
            CarDto car = carService.getByImei(attachBatchInfoMsg.getImei());
            attachmentBatch.setCarId(car.getCarId());
            attachmentBatch.setImei(attachBatchInfoMsg.getImei());
            attachmentBatch.setMachineName(car.getMachineName());
        }
        attachmentBatch.setUpdateTime(date);
        attachmentBatch.setCreateTime(date);


        // 构造附件表记录
        Double lon = attachBatchInfoMsg.getLon();
        Double lat = attachBatchInfoMsg.getLat();
        List<Attachment> attachmentList = new ArrayList<>(attachFileInfoList.size());
        int imgSum = 0;
        int videoSum = 0;
        for (AttachBatchInfoMsg.AttachFileInfo attachFileInfo : attachFileInfoList) {
            String attachId = StringUtil.getUUIDWithoutDash();
            Attachment attachment = new Attachment();
            attachment.setId(attachId);
            attachment.setAttachmentBatchId(attachmentBatchId);
            attachment.setPictureName(attachFileInfo.getFileName());
            attachment.setUpdateTime(date);
            attachment.setCreateTime(date);
            if (attachFileInfo.getFileName().contains(".png") || attachFileInfo.getFileName().contains(".jpg")) {
                imgSum++;
            }
            if (attachFileInfo.getFileName().contains(".mp4")) {
                videoSum++;
            }
            if (Objects.nonNull(lon)) {
                attachment.setLon(lon);
            }
            if (Objects.nonNull(lat)) {
                attachment.setLat(lat);
            }
            attachmentList.add(attachment);
        }

        attachmentBatch.setImgSum(imgSum);
        attachmentBatch.setVideoSum(videoSum);
        attachmentBatch.setAttachmentBatchType(AttachmentTypeConstant.VIDEO_TYPE);

        try {
            attachmentBatchDao.insertAttachmentBatch(attachmentBatch);
            attachmentDao.insertBatch(attachmentList);
        } catch (DuplicateKeyException duplicateKeyException) {
            log.warn("附件批次表重复插入,忽略异常,attachBatchInfoMsg={}", JSON.toJSONString(attachBatchInfoMsg));
        }
    }

    /**
     * 文件存储、文件数据范围存redis
     *
     * @param attachDataMsg
     */
    @Override
    public void processFileDataMsg(AttachDataMsg attachDataMsg) {
        String fileName = attachDataMsg.getFileName();
        Long offset = attachDataMsg.getOffset();
        Long length = attachDataMsg.getLength();
        // 文件名作为文件id
        String fileId = fileName.substring(0, fileName.indexOf("."));
        String key = String.join(REDIS_KEY_DELIMITER, RedisConstant.ATTACH_FILE_DATA_KEY_PREFIX, fileId, Objects.toString(offset), Objects.toString(length));
        String dataStr = redisService.get(key);
        dataStr = StrUtil.isBlank(dataStr) ? redisService.getFromMasterDefault(key) : dataStr;
        if (StrUtil.isBlank(dataStr)) {
            log.warn("redis找不到附件,key={}", key);
            redisService.del(key);
            return;
        }
        byte[] fileData = JSONObject.parseObject(dataStr, byte[].class);

        String totalPath = getTotalFilePath(filePathConfig.getAttachFile(), fileId);
        String totalFileName = getTotalFileName(totalPath, offset);
        JsonResult<Boolean> res = remoteMinioServiceFeign.putObject(RemoteVoiceUploadDto.builder()
                .bucketName(minioConfig.getBuckName())
                .fileName(totalFileName)
                .fileData(fileData).build()
        );
        if (!res.getData()) {
            log.error("processFileDataMsg exception_{}", attachDataMsg.getFileName());
        }
        //FileUtil.seekAndWrite(filePathConfig.getAttachFile(), fileName, offset, fileData);
        redisService.del(key);
    }

    private String getTotalFileName(String totalPath, Long offset) {
        DecimalFormat df = new DecimalFormat("0000000000");
        return totalPath + df.format(offset);
    }

    private String getTotalFilePath(String attachFile, String fileId) {
        String date = DateTimeUtil.getNowTimeyyyyMMdd();
        String hour = DateTimeUtil.getNowTimeHour();
        return attachFile + date + FileUtil.SEPARATOR + hour + FileUtil.SEPARATOR + fileId + FileUtil.SEPARATOR;
    }

    /**
     * 上传OSS并更新文件记录、删除文件数据范围、删除本地文件
     *
     * @param attachFileUploadFinishedMsg
     */
    @Override
    public void processFileUploadFinishedMsg(AttachFileUploadFinishedMsg attachFileUploadFinishedMsg) {
        String fileName = attachFileUploadFinishedMsg.getFileName();
        String fileId = fileName.substring(0, fileName.indexOf("."));
        String redisKey = RedisConstant.ATTACH_FILE_HASH_KEY_PREFIX + fileId;
        processFileUploadFinishedMsg(attachFileUploadFinishedMsg, redisKey);
    }

    @Override
    public void processFileChunkMsg(AttachFileChunkMsg attachFileChunkMsg) {
        String fileName = attachFileChunkMsg.getFileName();
        // 文件名作为文件id
        String fileId = fileName.substring(0, fileName.indexOf("."));
        String chunkStr = Objects.toString(attachFileChunkMsg.getChunk());
        String key = String.join(REDIS_KEY_DELIMITER, RedisConstant.ATTACH_FILE_CHUNK_KEY_PREFIX, fileId, chunkStr);
        String dataStr = redisService.get(key);
        byte[] fileData = JSONObject.parseObject(dataStr, byte[].class);
        String totalPath = getTotalFilePath(filePathConfig.getAttachFile(), fileId);
        String totalFileName = getTotalFileName(totalPath, Long.valueOf(attachFileChunkMsg.getChunk()));
        JsonResult<Boolean> res = remoteMinioServiceFeign.putObject(RemoteVoiceUploadDto.builder()
                .fileData(fileData)
                .bucketName(minioConfig.getBuckName())
                .fileName(totalFileName).build()
        );
        if (!res.getData()) {
            log.error("processFileChunkMsg exception_{}_{}", attachFileChunkMsg.getFileName(), attachFileChunkMsg.getChunk());
        }
        //FileUtil.writeChunkFile(filePathConfig.getAttachFile(), fileName, chunkStr, fileData);
        redisService.del(key);
    }

    @Override
    public void processFileChunkUploadFinishedMsg(AttachFileChunkUploadFinishedMsg attachFileUploadFinishedMsg) {
        String fileName = attachFileUploadFinishedMsg.getFileName();
        String fileId = fileName.substring(0, fileName.indexOf("."));
        String redisKey = RedisConstant.ATTACH_FILE_SET_KEY_PREFIX + fileId;
        //FileUtil.mergeChunkFile(filePathConfig.getAttachFile(), fileName, attachFileUploadFinishedMsg.getChunkNum());
        processFileUploadFinishedMsg(attachFileUploadFinishedMsg, redisKey);
    }

    /**
     * 处理视频上传结果
     *
     * @param ftpUploadMsg 视频上传结果
     */
    @Override
    public void processVideoUploadMsg(FtpUploadMsg ftpUploadMsg) {
        String imei = ftpUploadMsg.getImei();
        String answerNo = ftpUploadMsg.getAnswerNo();
        Integer result = ftpUploadMsg.getResult();
        // 如果imei和应答流水号为空，则无法定位上传任务
        LogUtil.info("收到视频上传结果, imei={}, answerNo={}, result={}", imei, answerNo, result == 0 ? "成功" : "失败");
        if (StringUtil.isBlank(imei) || StringUtil.isBlank(answerNo)) {
            LogUtil.info("imei和应答流水号为空, imei={}, answerNo={}", imei, answerNo);
            return;
        }
        CarDto car = carService.getByImei(imei);
        if (Objects.isNull(car)) {
            LogUtil.info("未找到对应车辆, imei={}", imei);
            return;
        }
        Integer downFlowId = StringUtil.parseIntegerByHex(answerNo);
        LambdaQueryWrapper<VideoStorage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(VideoStorage::getDownFlowId, downFlowId);
        queryWrapper.eq(VideoStorage::getDeviceId, car.getCarId());
        VideoStorage videoStorage = videoStorageMapper.selectOne(queryWrapper);
        if (Objects.isNull(videoStorage)) {
            LogUtil.info("未找到对应视频上传任务, imei={}, answerNo={}", imei, answerNo);
            return;
        }

        videoStorage.setDownFlowId(-1);
        // 如果上传成功
        if (result == 0) {
            // 如果状态是已取消，或者已经被删除，则删除已上传的文件和文件夹
            if (videoStorage.getDownloadStatus() == 1 || videoStorage.getDeleted() == 1) {
                boolean bool = FtpUtil.deleteVideo(imei, videoStorage.getDownloadUrl());
                LogUtil.info("id = {}, 设备：{}，上传任务已取消,删除结果为: {}", videoStorage.getId(), imei, bool ? "成功" : "失败");
                return;
            }

            // V7设备先不保存，先调用流媒体接口格式转换
            if (car.getMachineType() == MachineTypeID.V7) {
                String response = FtpUtil.fsToMp4(videoStorage, imei);
                if (StringUtil.isBlank(response) || !JSONUtil.parseObj(response).get("code").equals(0)) {
                    LogUtil.info("流媒体转换格式接口调用失败, imei={}, answerNo={}, id={}", imei, answerNo, videoStorage.getId());
                    videoStorage.setDownloadStatus(2);
                    videoStorage.setMessage(VideoUploadResultTranslation.VIDEO_FORMAT_CONVERSION_FAILED.getMsg());
                    videoStorageMapper.updateById(videoStorage);
                } else {
                    LogUtil.info("id = {}, 设备：{}，流媒体转换格式接口调用成功,结果为: {}", videoStorage.getId(), imei, response);
                }
                return;
            }
            /**
             * 视频合并处理：V6、V7Pro、V6Pro、V8、V8Pro设备需要调用流媒体接口合并视频
             * V6Pro说明：
             * - V6Pro与V7Pro在视频合并逻辑上保持一致
             * - 这些设备上传的视频文件需要经过流媒体服务合并处理
             * - 合并后的视频用于前端播放和下载
             */
            if (
                    car.getMachineType() == MachineTypeID.V6
                            || car.getMachineType() == MachineTypeID.V7PRO
                            || car.getMachineType() == MachineTypeID.V6PRO  // V6Pro：与V7Pro一样，需要调用流媒体接口合并视频
                            || car.getMachineType() == MachineTypeID.V8
                            || car.getMachineType() == MachineTypeID.V8PRO
            ) {
                String redisKey = RedisConstant.VIDEO_UPLOAD_COUNT + videoStorage.getId();
                Long decrement = redisService.decrement(redisKey, 1);
                if (decrement > 0) {
                    LogUtil.info("尚有文件上传中, 暂不发起合并 imei={}, answerNo={}, id={},decrement={}", imei, answerNo, videoStorage.getId(),decrement);
                    return;
                }
                String response = FtpUtil.mergeVideo(videoStorage, imei);
                if (StringUtil.isBlank(response) || !JSONUtil.parseObj(response).get("code").equals(0)) {
                    LogUtil.info("流媒体合并视频接口调用失败, imei={}, answerNo={}, id={}", imei, answerNo, videoStorage.getId());
                    videoStorage.setDownloadStatus(2);
                    videoStorage.setMessage(VideoUploadResultTranslation.VIDEO_MERGE_FAILED.getMsg());
                    videoStorageMapper.updateById(videoStorage);
                } else {
                    LogUtil.info("id = {}, 设备：{}，流媒体合并视频接口调用成功,结果为: {}", videoStorage.getId(), imei, response);
                }
                redisService.del(redisKey);
                return;
            }
            videoStorage.setDownloadStatus(3);
            Long videoFileSize = FtpUtil.getVideoFileSize(imei, videoStorage.getDownloadUrl());
            if (videoFileSize != null) {
                videoStorage.setFileSize(videoFileSize);
            }
        } else if (videoStorage.getDownloadStatus() == 0) {
            LogUtil.info("更新上传任务状态为失败, imei={}, answerNo={}, id={}", imei, answerNo, videoStorage.getId());
            videoStorage.setDownloadStatus(2);
            videoStorage.setMessage(VideoUploadResultTranslation.TERMINAL_UPLOAD_FAILED.getMsg());
        }
        videoStorage.setUpdateTime(DateTimeUtil.getUTCNowTime());
        LogUtil.info("imei:{}, 更新上传任务最终状态：videoStorage={}",imei,JSON.toJSONString(videoStorage));
        videoStorageMapper.updateById(videoStorage);
    }

    private void processFileUploadFinishedMsg(AttachFileUploadFinishedMsg attachFileUploadFinishedMsg, String redisKey) {
        String attachBatchId = attachFileUploadFinishedMsg.getAttachBatchId();
        String fileName = attachFileUploadFinishedMsg.getFileName();
        // 文件名作为文件id
        String fileId = fileName.substring(0, fileName.indexOf("."));

        String filePath = getTotalFilePath(filePathConfig.getAttachFile(), fileId);
        String totalFileName = filePath + fileName;
        int retryCount = 0;
        while ((retryCount++) < 5) {
            // 将分片合成
            JsonResult<Boolean> res = remoteMinioServiceFeign.composeFiles(minioConfig.getBuckName(), filePath, totalFileName, true);
            if (Objects.equals(res.getData(), Boolean.TRUE)) {
                break;
            } else {
                log.error("composeFiles error_{}", attachFileUploadFinishedMsg.getAttachBatchId());
                // 紧急测试，后续修改为消息重新投递消费
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        String url;
        String minioObjectName = totalFileName;
        try {
            // 将minio 合并后的文件下载到本地
            FileUtil.byteToFile(remoteMinioServiceFeign.getObjectByte(minioObjectName, minioConfig.getBuckName()).getData(), filePath, fileName);
            log.info("attachBatchId:{}, minio 合并文件成功：{}",attachBatchId, minioObjectName);
            // 如果是视频文件，进行转码处理（如果需要）
            if (attachFileUploadFinishedMsg.getFileType() == VIDEO_TYPE) {
                totalFileName = processVideoTranscodeIfNeeded(totalFileName,attachBatchId);
            }
            url = AliOSSUtil.upload(totalFileName, totalFileName);
        } catch (Exception e) {
            log.error("上传附件失败,msg={}", JSON.toJSONString(attachFileUploadFinishedMsg), e);
            return;
        } finally {
            FileUtil.delFile(totalFileName);
            remoteMinioServiceFeign.deleteObject(minioObjectName, minioConfig.getBuckName());
        }
        String date = DateTimeUtil.getUTCNowTime();

        Attachment attachment = new Attachment();
        attachment.setAttachmentBatchId(attachBatchId);
        attachment.setPictureName(fileName);
        attachment.setUrl(url);
        attachment.setUpdateTime(date);
        attachmentDao.update(attachment);
        if (Objects.nonNull(attachFileUploadFinishedMsg.getSerialNo())) {
            // 更新指令历史表
            RemoteAttachmentReqDto remoteAttachmentReqDto = new RemoteAttachmentReqDto();
            remoteAttachmentReqDto.setAttachmentBatchId(attachBatchId);
            remoteAttachmentReqDto.setSerNO(attachFileUploadFinishedMsg.getSerialNo());
            remoteAttachmentReqDto.setRespTime(DateTimeUtil.StringToDateTime(date));
            carService.updateAttachmentBatchId(remoteAttachmentReqDto);
        }

        redisService.del(redisKey);
    }


    /**
     * 处理视频转码（如果需要）
     * 统一处理视频文件的转码逻辑：检查文件有效性、编码格式和容器格式，决定是否需要转码
     *
     * @param localFilePath 原始视频文件路径
     * @return 转码后的文件路径，如果不需要转码或转码失败则返回原始路径
     */
    public String processVideoTranscodeIfNeeded(String localFilePath,String attachBatchId) {
        if (localFilePath == null || localFilePath.isEmpty()) {
            log.warn("attachBatchId:{},视频文件路径为空，跳过转码处理", attachBatchId);
            return localFilePath;
        }

        // 获取视频文件信息
        MultimediaInfo info = JaveUtils.getInfo(localFilePath);
        if (info == null) {
            log.warn("attachBatchId:{},无法获取视频文件信息，跳过转码: {}", attachBatchId,localFilePath);
            return localFilePath;
        }

        // 前置检查：验证文件是否有效
        if (!JaveUtils.preValidVideoFileCheck(localFilePath, info)) {
            log.warn("attachBatchId:{},视频文件验证失败，跳过转码: {}",attachBatchId, localFilePath);
            return localFilePath;
        }

        // 生成临时文件路径
        String tmpFilePath = generateTmpFilePath(localFilePath);

        // 检查是否为 H.264 编码
        boolean isH264Codec = JaveUtils.videoFileIsH264Codec(localFilePath, info);
        if (isH264Codec) {
            // 如果是 H.264 编码，检查容器格式是否为 MP4
            boolean isMp4Format = JaveUtils.isMp4VideoFormat(localFilePath, info);
            if (!isMp4Format) {
                log.info("attachBatchId:{},文件：{} 需要进行文件格式转码（重新封装为MP4）",attachBatchId, localFilePath);
                return JaveUtils.repackageToMP4(localFilePath, tmpFilePath);
            } else {
                log.info("attachBatchId:{},文件：{} 已经是 H.264 编码且格式为 MP4，无需转码", attachBatchId,localFilePath);
                return localFilePath;
            }
        } else {
            // 如果不是 H.264 编码，需要进行转码
            log.info("attachBatchId{},文件：{} 需要进行转码（转换为 H.264）", attachBatchId,localFilePath);
            return JaveUtils.convert2H264(localFilePath, tmpFilePath);
        }
    }


    /**
     * 生成临时文件路径
     *
     * @param totalFileName
     * @return
     */
    public String generateTmpFilePath(String totalFileName) {
        int fileExtDelimiterIndex = totalFileName.lastIndexOf(FILE_EXT_DELIMITER);
        String tmpFilePath = totalFileName.substring(0, fileExtDelimiterIndex) + TMP_FILE_SUFFIX + totalFileName.substring(fileExtDelimiterIndex);
        return tmpFilePath;
    }

    public static void main(String[] args) {
        AttachFileServiceImpl attachFileService = new AttachFileServiceImpl();
        String b = attachFileService.processVideoTranscodeIfNeeded("C:\\Users\\zch\\Downloads\\02_01_6403_03_ad4a36863718434dac69be4bdb532679_H264_H264_H264.mp4", "123");
        System.out.println(b);
    }
}
