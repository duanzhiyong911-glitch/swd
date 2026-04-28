package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.pojo.CarInfoMsg;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.service.PositionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_OPEN_CAR_INFO,
        consumerGroup = RocketMQConstant.GROUP_OPEN_CAR_INFO
)
public class QueueListenerOpenCarInfo implements RocketMQListener<String> {

    @Autowired
    private PositionService positionService;

    @Override
    public void onMessage(String respMsg) {
        try {
            if (StringUtils.isBlank(respMsg)) {
                return;
            }
            MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
            int msgId = mqMsg.getMsgId();
            if (MqMsgIdConstant.QUEUE_CAR_INFO_ID == msgId) {
                log.info("收到网关车辆信息数据={}", respMsg);
                CarInfoMsg carInfoMsg = JSON.parseObject(mqMsg.getData().toString(), CarInfoMsg.class);
                positionService.carInfoHandle(carInfoMsg);
            } else {
                log.debug("未知ID类型，内容为[{}]", respMsg);
            }
        } catch (Exception e) {
            log.error("数据{}，MQ消费异常{}", respMsg, e);
        }
    }

}
