package com.swd.ljdw.general.service.third.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.general.service.mq.MQProducer;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class BaseCallbackServiceImpl<T> {

    @Autowired
    private MQProducer mqProducer;

    protected void sendMessage(String routingKey, T message) {
        if (message instanceof String) {
            mqProducer.sendDataToAppPushMsgQueue(routingKey, (String) message);
        } else {
            mqProducer.sendDataToAppPushMsgQueue(routingKey, JSON.toJSONString(message));
        }
    }
}
