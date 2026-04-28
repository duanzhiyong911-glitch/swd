package com.swd.ljdw.multimedia.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.multimedia.constant.MQConstant;
import com.swd.ljdw.multimedia.constant.RocketMqConstant;
import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.service.VoiceService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@Slf4j
@RocketMQMessageListener(topic = RocketMqConstant.TOPIC_GATEWAY_VOICE,
        selectorExpression = "*",
        consumerGroup = RocketMqConstant.GROUP_GATEWAY_VOICE,
        consumeMode = ConsumeMode.ORDERLY)
public class GatewayVoiceConsumer implements RocketMQListener<MessageExt> {

    private static final String PROFILE_INTERNAL = "internal";

    @Value("${spring.profiles.active:}")
    private String profile;

    @Autowired
    private VoiceService voiceService;


    @Override
    public void onMessage(MessageExt messageExt) {
        try {
            if (profile.contains(PROFILE_INTERNAL)) {
                log.info("国内设备，不上传录音");
                return;
            }

            String respMsg = new String(messageExt.getBody(), StandardCharsets.UTF_8);
            MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
            int msgId = mqMsg.getMsgId();
            if (MQConstant.QUEUE_VOICE_ID == msgId) {
                Voice voice = JSONObject.parseObject(mqMsg.getData().toString(), Voice.class);
                log.info("收到网关录音数据voiceId={} imei={}", voice.getVoiceId(), voice.getImei());
                voiceService.gatewayVoiceInsert(voice);
            } else if (MQConstant.QUEUE_VOICE_CHUNK_ID == msgId) {
                Voice voice = JSONObject.parseObject(mqMsg.getData().toString(), Voice.class);
                log.info("收到网关录音数据imei={} temFileName={}", voice.getImei(), voice.getVoiceId());
                voiceService.saveVoiceChunk(voice);
            } else if (MQConstant.QUEUE_VOICE_CHUNK_UPLOAD_FINISHED_ID == msgId) {
                Voice voice = JSONObject.parseObject(mqMsg.getData().toString(), Voice.class);
                log.info("收到网关录音上传完成消息imei={} temFileName={}", voice.getImei(), voice.getVoiceId());
                voiceService.gatewayVoiceChunkInsert(voice);
            }
        } catch (Exception e) {
            log.error("MQ消费异常", e);
        }

    }
}
