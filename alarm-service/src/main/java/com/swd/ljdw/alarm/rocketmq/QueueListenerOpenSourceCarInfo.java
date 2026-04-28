package com.swd.ljdw.alarm.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.dto.mq.CarInfoChangeMsg;
import com.swd.ljdw.alarm.service.OpenSourceService;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/8/5
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_OPEN_SOURCE_CAR_INFO, consumerGroup = RocketMQConstant.GROUP_OPEN_SOURCE_CAR_INFO)
public class QueueListenerOpenSourceCarInfo implements RocketMQListener<String> {
    @Autowired
    private OpenSourceService openSourceService;

    @Override
    public void onMessage(String carInfoStr) {
        log.info("queueListenerOpenSourceCarInfo接收到消息:{}", carInfoStr);
        try {
            if (StringUtils.isBlank(carInfoStr)) {
                return;
            }

            CarInfoChangeMsg carInfoChangeMsg = JSON.parseObject(carInfoStr, CarInfoChangeMsg.class);
            openSourceService.processCarInfoChangeMsg(carInfoChangeMsg);
        } catch (Exception e) {
            log.error("queueListenerOpenSourceCarInfo消费异常,消息:{}", carInfoStr, e);
        }
    }
}
