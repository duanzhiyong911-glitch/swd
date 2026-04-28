package com.swd.ljdw.commons.sync.car.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.sync.car.service.CarJoinService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2024/12/30
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_SYNC_CAR_JOIN,
        consumerGroup = RocketMQConstant.GROUP_SYNC_CAR_JOIN
)
public class QueueListenerCarJoin implements RocketMQListener<SyncCarJoinMsg> {
    @Autowired
    private CarJoinService carJoinService;

    @Override
    public void onMessage(SyncCarJoinMsg message) {
        log.info("设备表同步消息: {}", JSON.toJSONString(message));
        try {
            carJoinService.sync(message);
        } catch (Exception ex) {
            log.error("设备表同步消息失败", ex);
        }
    }
}
