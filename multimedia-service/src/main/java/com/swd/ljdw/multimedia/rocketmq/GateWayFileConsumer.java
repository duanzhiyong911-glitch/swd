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
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@Slf4j
@RocketMQMessageListener(topic = RocketMqConstant.TOPIC_GATEWAY_FILE,
        selectorExpression = "*",
        consumerGroup = RocketMqConstant.GROUP_GATEWAY_FILE,
        consumeMode = ConsumeMode.ORDERLY)
public class GateWayFileConsumer implements RocketMQListener<MessageExt> {
    @Autowired
    private AttachFileService attachFileService;
    @Autowired
    private MQProducer mqProducer;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = null;
        try {
            respMsg = new String(messageExt.getBody(), StandardCharsets.UTF_8);
            MqMsg mqMsg = JSON.parseObject(respMsg,MqMsg.class);
            int msgId = mqMsg.getMsgId();
            String data = mqMsg.getData().toString();
            if (MQConstant.MQ_MSG_ID_FILE_BATCH == msgId) {
                log.info("文件批次信息={}", respMsg);
                AttachBatchInfoMsg attachBatchInfoMsg = JSONObject.parseObject(data, AttachBatchInfoMsg.class);
                attachFileService.processFileBatchMsg(attachBatchInfoMsg);
            } else if (MQConstant.MQ_MSG_ID_FILE_DATA == msgId) {
                log.info("文件数据信息={}", respMsg);
                AttachDataMsg attachDataMsg = JSONObject.parseObject(data, AttachDataMsg.class);
                attachFileService.processFileDataMsg(attachDataMsg);
            } else if (MQConstant.MQ_MSG_ID_FILE_CHUNK == msgId) {
                log.info("文件数据信息={}", respMsg);
                AttachFileChunkMsg attachDataMsg = JSON.parseObject(data, AttachFileChunkMsg.class);
                attachFileService.processFileChunkMsg(attachDataMsg);
            } else if (MQConstant.MQ_MSG_ID_FILE_UPLOAD_FINISHED == msgId || MQConstant.MQ_MSG_ID_FILE_CHUNK_UPLOAD_FINISHED == msgId) {
                log.info("文件上传完成信息={}", respMsg);
                mqProducer.send(RocketMqConstant.TOPIC_GATEWAY_FILE_UPLOAD_FINISHED, respMsg);
            } else {
                log.info("GateWayFileConsumer 未知ID类型，内容为[{}]", respMsg);
            }
        } catch (Exception e) {
            log.error("GateWayFileConsumer 数据{}，MQ消费异常", respMsg, e);
        }
    }
}
