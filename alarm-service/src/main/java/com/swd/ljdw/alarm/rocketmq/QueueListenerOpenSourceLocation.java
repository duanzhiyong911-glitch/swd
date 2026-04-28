package com.swd.ljdw.alarm.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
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
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_OPEN_SOURCE_LOCATION, consumeThreadNumber=64, consumerGroup = RocketMQConstant.GROUP_OPEN_SOURCE_LOCATION)
public class QueueListenerOpenSourceLocation implements RocketMQListener<String> {
    @Autowired
    private OpenSourceService openSourceService;

    @Override
    public void onMessage(String positionMsg) {
        log.debug("open_source_location_queue接收到消息:{}", positionMsg);
        try {
            if (StringUtils.isBlank(positionMsg)) {
                return;
            }
            PositionDto position = JSON.parseObject(positionMsg, PositionDto.class);
            openSourceService.pushLocationToSpecifyPlatform(position);
        } catch (Exception e) {
            log.error("open_source_location_queue消费异常,消息:{}", positionMsg, e);
        }
    }
}
