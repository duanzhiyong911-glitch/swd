package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.service.ToClientCarService;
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
 * @author zcone
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT,
        selectorExpression = RocketMQConstant.TAG_CLIENT_DELETE,
        consumerGroup = RocketMQConstant.GROUP_CAR_DELETE
)
public class QueueListenerClientCarDelete implements RocketMQListener<MessageExt> {

    @Autowired
    private ToClientCarService toClientCarService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse(StringUtils.EMPTY);
        log.info("异步处理C端APP车辆删除:{}", respMsg);
        try {
            Car car = JSONObject.parseObject(respMsg, Car.class);
            toClientCarService.handleMqCarDelete(car);
        } catch (Exception e) {
            log.error("异步处理C端APP车辆删除消费异常,消息:{" + respMsg + "}", e);
        }
    }

}
