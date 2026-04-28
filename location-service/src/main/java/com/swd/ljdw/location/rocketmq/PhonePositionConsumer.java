package com.swd.ljdw.location.rocketmq;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.location.entity.po.PhonePosition;
import com.swd.ljdw.location.service.PhonePositionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * @author zcone
 */
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_CLIENT_PHONE_POSITION,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_PHONE_POSITION,
        consumeMode = ConsumeMode.ORDERLY)
public class PhonePositionConsumer implements RocketMQListener<MessageExt> {

    @Autowired
    private PhonePositionService phonePositionService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map((bodyByteArr) -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse(StrUtil.EMPTY);
        try {
            log.info("phone_position收到消息=" + respMsg);
            PhonePosition phonePosition = JSON.parseObject(respMsg, PhonePosition.class);
            phonePositionService.handlePosition(phonePosition);
        } catch (Exception e) {
            log.error("phone_position_queue队列MQ消费异常，消息内容：" + respMsg, e);
        }
    }
}
