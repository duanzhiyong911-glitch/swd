package com.swd.ljdw.multimedia.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.service.ToClientVoiceService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_VOICE_TOTAL_TIME,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_VOICE_TOTAL_TIME
)
public class QueueListenerClientVoice implements RocketMQListener<MessageExt> {

    @Autowired
    private ToClientVoiceService toClientVoiceService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse(StringUtils.EMPTY);
        try {
            MqMsg mqMsg = JSON.parseObject(respMsg,MqMsg.class);
            int msgId = mqMsg.getMsgId();
            if (MqMsgIdConstant.QUEUE_GENERAL_VOICE_ID.equals(msgId)) {
                Voice voice = JSONObject.parseObject(mqMsg.getData().toString(), Voice.class);
                log.info("收到网关普通录音数据voiceId={},imei={}", voice.getVoiceId(), voice.getImei());
                toClientVoiceService.gatewayGeneralVoiceUsedTime(voice);
            }
            if (MqMsgIdConstant.QUEUE_HD_VOICE_ID.equals(msgId)) {
                Voice voice = JSONObject.parseObject(mqMsg.getData().toString(), Voice.class);
                log.info("收到网关高清录音数据voiceId={},imei={}", voice.getVoiceId(), voice.getImei());
                toClientVoiceService.gatewayHDVoiceUsedTime(voice);
            }
        } catch (Exception e) {
            log.error("C端录音扣除时长消费异常,消息:{" + respMsg + "}", e);
        }
    }

}
