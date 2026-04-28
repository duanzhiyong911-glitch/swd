package com.swd.ljdw.multimedia.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.multimedia.constant.MQConstant;
import com.swd.ljdw.multimedia.constant.RocketMqConstant;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.entity.pojo.video.FtpUploadMsg;
import com.swd.ljdw.multimedia.service.AttachFileService;
import com.swd.ljdw.multimedia.util.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * @author LSY
 * @since 2025/9/5
 */
@Service
@Slf4j
@RocketMQMessageListener(topic = RocketMqConstant.TOPIC_GATEWAY_FILE_UPLOAD_FINISHED,
        consumerGroup = RocketMqConstant.GROUP_GATEWAY_FILE_UPLOAD_FINISHED)
public class GatewayFileUploadFinishedConsumer implements RocketMQListener<MessageExt> {
    @Autowired
    private AttachFileService attachFileService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = null;
        try {
            respMsg = new String(messageExt.getBody(), StandardCharsets.UTF_8);
            MqMsg mqMsg = JSON.parseObject(respMsg,MqMsg.class);
            int msgId = mqMsg.getMsgId();
            String data = mqMsg.getData().toString();
            if (MQConstant.MQ_MSG_ID_FILE_UPLOAD_FINISHED == msgId) {
                log.info("文件上传完成信息={}", respMsg);
                AttachFileUploadFinishedMsg attachFileUploadFinishedMsg = JSONObject.parseObject(data, AttachFileUploadFinishedMsg.class);
                attachFileService.processFileUploadFinishedMsg(attachFileUploadFinishedMsg);
            } else if (MQConstant.MQ_MSG_ID_FILE_CHUNK_UPLOAD_FINISHED == msgId) {
                log.info("文件上传完成信息={}", respMsg);
                AttachFileChunkUploadFinishedMsg attachFileUploadFinishedMsg = JSONObject.parseObject(data, AttachFileChunkUploadFinishedMsg.class);
                attachFileService.processFileChunkUploadFinishedMsg(attachFileUploadFinishedMsg);
            } else if (MQConstant.MQ_MSG_ID_FILE_VIDEO_UPLOAD_FINISHED == msgId) {
                // 视频云存储文件上传完成信息处理
                LogUtil.info("视频云存储文件上传完成信息={}", respMsg);
                FtpUploadMsg ftpUploadMsg = JSONObject.parseObject(data, FtpUploadMsg.class);
                attachFileService.processVideoUploadMsg(ftpUploadMsg);
            } else {
                log.info("GatewayFileUploadFinishedConsumer 未知ID类型，内容为[{}]", respMsg);
            }
        } catch (Exception e) {
            log.error("GatewayFileUploadFinishedConsumer 数据{}，MQ消费异常", respMsg, e);
        }
    }
}
