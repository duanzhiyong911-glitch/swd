package com.swd.ljdw.multimedia.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.multimedia.constant.MQConstant;
import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.service.impl.MergeVoiceServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * @author admin
 */
@Service
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.MERGE_QUEUE_VOICE,
        selectorExpression = "*",
        consumerGroup = RocketMQConstant.GROUP_MERGE_QUEUE_VOICE,
        consumeMode = ConsumeMode.ORDERLY)
public class QueueListenerMergeVoice implements RocketMQListener<MessageExt> {

    @Autowired
    private MergeVoiceServiceImpl mergeVoiceService;

    @Override
    public void onMessage(MessageExt messageExt) {
        try {
            String respMsg = new String(messageExt.getBody(), StandardCharsets.UTF_8);
            MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
            int msgId = mqMsg.getMsgId();
            if (MQConstant.QUEUE_MERGE_VOICE_ID == msgId) {
                Voice voice = JSONObject.parseObject(mqMsg.getData().toString(), Voice.class);
                log.info("录音合并设备：{} 收到网关录音数据：{}", voice.getImei(), respMsg);
                mergeVoiceService.gatewayVoiceInsert(voice);
            } else if (MQConstant.QUEUE_MERGE_VOICE_EVENT_ID == msgId) {
                Voice voice = JSONObject.parseObject(mqMsg.getData().toString(), Voice.class);
                log.info("录音合并设备：{} 收到maintain录音数据【合并事件】", voice.getImei());
                mergeVoiceService.mergeVoiceFileEventHandle(voice);
            }
        } catch (Exception e) {
            log.error("MQ消费异常", e);
        }
    }
}
