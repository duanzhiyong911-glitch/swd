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
 * @Description 设备激活队列-服务延长
 * @Author ZCone
 * @Since 2023/4/27 3:08
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_SERVICE_EXTENSION,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_SERVICE_EXTENSION
)
public class QueueListenerServiceExtension implements RocketMQListener<MessageExt> {

    @Autowired
    private ToClientCarService toClientCarService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse(StringUtils.EMPTY);
        log.info("maintain设备激活队列-C端服务延长:{}", respMsg);
        try {
            Car car = JSONObject.parseObject(respMsg, Car.class);
            toClientCarService.handleServiceExtension(car);
        } catch (Exception e) {
            log.error("maintain设备激活队列-C端服务延长消费异常,消息:{}", respMsg, e);
        }
    }

}
