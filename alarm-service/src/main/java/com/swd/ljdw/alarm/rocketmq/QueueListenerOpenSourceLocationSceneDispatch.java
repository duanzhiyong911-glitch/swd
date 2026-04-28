package com.swd.ljdw.alarm.rocketmq;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.LocationSceneDispatchService;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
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
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_OPEN_SOURCE_LOCATION, consumerGroup = RocketMQConstant.GROUP_OPEN_SOURCE_LOCATION_SCENE_DISPATCH)
public class QueueListenerOpenSourceLocationSceneDispatch implements RocketMQListener<String> {
    @Autowired
    private LocationSceneDispatchService locationSceneDispatchService;

    @Override
    public void onMessage(String posStr) {
        log.info("ljdw_location_scene_dispatch接收到消息:{}", posStr);
        if (StrUtil.isBlank(posStr)) {
            return;
        }
        PositionDto position = JSON.parseObject(posStr, PositionDto.class);
        locationSceneDispatchService.dispatch(position);
    }
}
