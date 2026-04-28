package com.swd.ljdw.pay.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.pay.constant.RocketConstant;
import com.swd.ljdw.pay.constant.SendStatusEnum;
import com.swd.ljdw.pay.entity.po.MqMsg;
import com.swd.ljdw.pay.entity.po.MqSendNotify;
import com.swd.ljdw.pay.mapper.core.MqMapper;
import com.swd.ljdw.pay.service.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.client.producer.selector.SelectMessageQueueByHash;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * @author yanzu
 * @description rocketmq服务实现
 * @create 2023-11-06 14:32
 **/
@Slf4j
@Service
public class MQProducerImpl implements MQProducer {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

//    @Autowired
//    private RocketMqConfig rocketMqConfig;

    @Autowired
    private MqMapper mqMapper;

    @Override
    public void sendNormalMsg(String msg) {
        MqMsg<String> mqMsg = new MqMsg<>();
        mqMsg.setData(msg);
        SendResult result = send(RocketConstant.callbackTopic, JSON.toJSONString(mqMsg));
        MqSendNotify notify = new MqSendNotify();
        notify.setOutTradeNo(msg);
        if (Objects.nonNull(result)){
            //不抛异常，就说明发送成功
            try{
                SendStatus sendStatus = result.getSendStatus();
                log.info("投递返回结果 {}",sendStatus);
                notify.setSendStatus(SendStatusEnum.SEND_SUCCESS.getSendStatus());
                mqMapper.update(notify);
            }catch (Exception e){
                notify.setSendStatus(SendStatusEnum.SEND_FAIL.getSendStatus());
                mqMapper.update(notify);
            }
        }
    }

    @Override
    public void sendYZHMsg(String msg) {
        MqMsg<String> mqMsg = new MqMsg<>();
        mqMsg.setData(msg);
        SendResult result = send(RocketConstant.TOPIC_YZH_PAY_CALLBACK, JSON.toJSONString(mqMsg));
        MqSendNotify notify = new MqSendNotify();
        notify.setOutTradeNo(msg);
        if (Objects.nonNull(result)){
            //不抛异常，就说明发送成功
            try{
                SendStatus sendStatus = result.getSendStatus();
                log.info("投递返回结果 {}",sendStatus);
                notify.setSendStatus(SendStatusEnum.SEND_SUCCESS.getSendStatus());
                mqMapper.update(notify);
            }catch (Exception e){
                notify.setSendStatus(SendStatusEnum.SEND_FAIL.getSendStatus());
                mqMapper.update(notify);
            }
        }
    }

    @Override
    public void sendDelayMsg(String msg, Integer second) {
        sendDelayAny(RocketConstant.callbackTopic, msg, second);
    }

    /**
     * 普通消息
     */
    private SendResult send(String topic, String body) {
        log.info("[{}] {}", topic, body);
        return rocketMQTemplate.syncSend(topic, body);
    }

    /**
     * 异步发送
     */
    private void asyncSend(String topic, String body, SendCallback callback) {
        rocketMQTemplate.asyncSend(topic, body, callback);
    }

    /**
     * 顺序消息
     */
    private void sendOrder(String topic, String body, String hash) {
        rocketMQTemplate.sendOneWayOrderly(topic, body, hash);
    }

    /**
     * 延迟消息+顺序消息,比如希望1秒之后吧消息发送到指定队列，任意时间
     **/
    private SendResult sendDelayOrderAny(String topic, String body, String hash, int seconds) throws Exception {
        DefaultMQProducer producer = rocketMQTemplate.getProducer();
        producer.start();
        Message message = new Message(topic, body.getBytes());
        message.setDelayTimeSec(seconds);
        SendResult result = producer.send(message, new SelectMessageQueueByHash(), hash);
        producer.shutdown();
        return result;
    }

    /**
     * 延迟消息任意时间
     * seconds:秒
     */
    private SendResult sendDelayAny(String topic, String body, int seconds) {
        return rocketMQTemplate.syncSendDelayTimeSeconds(topic, body, seconds);
    }
}
