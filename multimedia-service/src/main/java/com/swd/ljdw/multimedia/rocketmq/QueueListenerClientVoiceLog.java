package com.swd.ljdw.multimedia.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceLog;
import com.swd.ljdw.multimedia.service.ClientVoiceLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * @Description 录音日志
 * @Author ZCone
 * @Since 2023/6/13 17:31
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_VOICE_LOG,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_VOICE_LOG
)
public class QueueListenerClientVoiceLog implements RocketMQListener<MessageExt> {

    @Autowired
    private ClientVoiceLogService clientVoiceLogService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse(StringUtils.EMPTY);
        log.info("client_voice_log接收到消息:{}", respMsg);
        try {
            ClientVoiceLog clientVoiceLog = JSON.parseObject(respMsg, ClientVoiceLog.class);
            clientVoiceLogService.save(clientVoiceLog);
        } catch (Exception e) {
            log.error("监听录音日志消息,MQ消费异常,消息:{" + respMsg + "}", e);
        }
    }

}
