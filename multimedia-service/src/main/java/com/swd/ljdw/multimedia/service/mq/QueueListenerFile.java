package com.swd.ljdw.multimedia.service.mq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.multimedia.constant.MQConstant;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.service.AttachFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * @author LSY
 * @since 2022/11/10
 */
//@Service(QueueListenerFile.BEAN_NAME)
//@Slf4j
//public class QueueListenerFile implements MessageListener {
//    public static final String BEAN_NAME = "queueListenerFile";
//    @Autowired
//    private AttachFileService attachFileService;
//
//    @Override
//    public void onMessage(Message message) {
//        String respMsg = null;
//        try {
//            respMsg = new String(message.getBody(), StandardCharsets.UTF_8);
//            MqMsg mqMsg = JSON.parseObject(respMsg,MqMsg.class);
//            int msgId = mqMsg.getMsgId();
//            String data = mqMsg.getData().toString();
//            if (MQConstant.MQ_MSG_ID_FILE_BATCH == msgId) {
//                log.info("文件批次信息={}", respMsg);
//                AttachBatchInfoMsg attachBatchInfoMsg = JSONObject.parseObject(data, AttachBatchInfoMsg.class);
//                attachFileService.processFileBatchMsg(attachBatchInfoMsg);
//            } else if (MQConstant.MQ_MSG_ID_FILE_DATA == msgId) {
//                log.info("文件数据信息={}", respMsg);
//                AttachDataMsg attachDataMsg = JSONObject.parseObject(data, AttachDataMsg.class);
//                attachFileService.processFileDataMsg(attachDataMsg);
//            } else if (MQConstant.MQ_MSG_ID_FILE_UPLOAD_FINISHED == msgId) {
//                log.info("文件上传完成信息={}", respMsg);
//                AttachFileUploadFinishedMsg attachFileUploadFinishedMsg = JSONObject.parseObject(data, AttachFileUploadFinishedMsg.class);
//                attachFileService.processFileUploadFinishedMsg(attachFileUploadFinishedMsg);
//            } else if (MQConstant.MQ_MSG_ID_FILE_CHUNK == msgId) {
//                log.info("文件数据信息={}", respMsg);
//                AttachFileChunkMsg attachDataMsg = JSON.parseObject(data, AttachFileChunkMsg.class);
//                attachFileService.processFileChunkMsg(attachDataMsg);
//            } else if (MQConstant.MQ_MSG_ID_FILE_CHUNK_UPLOAD_FINISHED == msgId) {
//                log.info("文件上传完成信息={}", respMsg);
//                AttachFileChunkUploadFinishedMsg attachFileUploadFinishedMsg = JSONObject.parseObject(data, AttachFileChunkUploadFinishedMsg.class);
//                attachFileService.processFileChunkUploadFinishedMsg(attachFileUploadFinishedMsg);
//            } else {
//                log.info("QueueListenerFile 未知ID类型，内容为[{}]", respMsg);
//            }
//        } catch (Exception e) {
//            log.error("QueueListenerFile 数据{}，MQ消费异常{}", respMsg, e);
//        }
//    }
//}
