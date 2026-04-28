package com.swd.ljdw.user.rabbitmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.CarInfoConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.user.entity.pojo.CarInfoChangeMsg;
import com.swd.ljdw.user.service.DriverPunchService;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/6/20
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_DELAY_ACC_OFF,
        consumerGroup = RocketMQConstant.GROUP_DELAY_ACC_OFF
)
public class QueueListenerCarInfoDelay implements RocketMQListener<MessageExt> {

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
            log.info("QueueListenerCarInfoDelay收到数据:{}", respMsg);
            CarInfoChangeMsg carInfoChangeMsg = JSON.parseObject(respMsg, CarInfoChangeMsg.class);
            this.processCarInfoChangeMsgDelay(carInfoChangeMsg);
        } catch (Exception e) {
            log.error("QueueListenerCarInfoDelay 数据{}，MQ消费异常{}", respMsg, e);
        }
    }

    private void processCarInfoChangeMsgDelay(CarInfoChangeMsg carInfoChangeMsg) {
        if (Objects.isNull(carInfoChangeMsg)) {
            return;
        }

        List<CarInfoChangeMsg.ChangeMsg> changeList = carInfoChangeMsg.getChangeList();
        if (CollectionUtils.isEmpty(changeList)) {
            return;
        }

        for (CarInfoChangeMsg.ChangeMsg changeMsg : changeList) {
            if (Objects.equals(changeMsg.getCarInfoType(), CarInfoConstant.ACC)) {
                driverPunchService.tryPunch(carInfoChangeMsg.getImei(), changeMsg, carInfoChangeMsg.getChangeTime());
            }
        }
    }

}
