package com.swd.ljdw.user.rabbitmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.user.entity.pojo.PunchMsg;
import com.swd.ljdw.user.service.DriverPunchService;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/6/19
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_RFID_PUNCH,
        consumerGroup = RocketMQConstant.GROUP_RFID_PUNCH
)
public class QueueListenerPunch implements RocketMQListener<MessageExt> {

    @Autowired
    private DriverPunchService driverPunchService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        try {
            if (StringUtil.isBlank(respMsg)) {
                return;
            }
            log.info("QueueListenerPunch收到数据:{}", respMsg);
            PunchMsg punchMsg = JSON.parseObject(respMsg, PunchMsg.class);
            driverPunchService.processRfidPunch(punchMsg);
        } catch (Exception e) {
            log.error("QueueListenerPunch 数据{}，MQ消费异常{}", respMsg, e);
        }
    }

}
