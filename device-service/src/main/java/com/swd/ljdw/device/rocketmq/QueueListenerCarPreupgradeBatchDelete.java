package com.swd.ljdw.device.rocketmq;

import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.service.CarService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2024/4/10
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CAR_PREUPGRADE_BATCH_DELETE,
        consumerGroup = RocketMQConstant.GROUP_CAR_PREUPGRADE_BATCH_DELETE
)
public class QueueListenerCarPreupgradeBatchDelete implements RocketMQListener<String> {
    @Autowired
    private CarService carService;

    @Override
    public void onMessage(String message) {
        log.info("收到失效预升级批次消息={}", message);
        carService.deleteCarUpgradeBatch(Long.valueOf(message));
    }
}
