package com.swd.ljdw.location.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.location.consumer.service.GwBluetoothPositionService;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.feign.dto.MqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author admin
 */
@Service
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_GATEWAY_POSITION_BLUETOOTH,
        selectorExpression = "*",
        consumerGroup = RocketMQConstant.GROUP_GATEWAY_POSITION_BLUETOOTH,
        consumeMode = ConsumeMode.ORDERLY)
public class BluetoothPositionConsumer implements RocketMQListener<MessageExt> {

    @Autowired
    private GwBluetoothPositionService positionService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = "";
        try {
            respMsg = new String(messageExt.getBody(), "UTF-8");
            MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
            int msgId = mqMsg.getMsgId();
            if (MqMsgIdConstant.QUEUE_POSITION_ID == msgId) {
                log.info("BluetoothPositionConsumer 收到网关定位蓝牙数据={}", respMsg);
                GwPosition position = JSONObject.parseObject(mqMsg.getData().toString(), GwPosition.class);
                positionService.positionHandle(position);
            } else {
                log.info("BluetoothPositionConsumer 未知ID类型，内容为[{}]", respMsg);
            }
        } catch (Exception e) {
            log.error("BluetoothPositionConsumer 数据{}，MQ消费异常{}", respMsg, e);
        }
    }
}
