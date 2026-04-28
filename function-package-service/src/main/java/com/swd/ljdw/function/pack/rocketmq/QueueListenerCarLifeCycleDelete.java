package com.swd.ljdw.function.pack.rocketmq;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.function.pack.entity.dto.mq.CarLifeCycleEventDto;
import com.swd.ljdw.function.pack.service.CarFunctionService;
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
 * @since 2023/12/19
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CAR_LIFE_CYCLE,
        consumerGroup = RocketMQConstant.GROUP_CAR_LIFE_CYCLE_DELETE,
        selectorExpression = RocketMQConstant.TAG_CAR_LIFE_CYCLE_DELETE)
public class QueueListenerCarLifeCycleDelete implements RocketMQListener<MessageExt> {
    @Autowired
    private CarFunctionService carFunctionService;

    @Override
    public void onMessage(MessageExt message) {
        String respMsg = Optional.ofNullable(message)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        if (CharSequenceUtil.isBlank(respMsg)) {
            return;
        }
        log.info("功能包服务收到设备删除事件消息: {}", respMsg);
        try {
            CarLifeCycleEventDto carLifeCycleEvent = JSON.parseObject(respMsg, CarLifeCycleEventDto.class);
            carFunctionService.clearFunctionCache(carLifeCycleEvent);
        } catch (Exception e) {
            log.error("功能包服务处理设备删除事件消息失败: {}", respMsg, e);
        }
    }
}
