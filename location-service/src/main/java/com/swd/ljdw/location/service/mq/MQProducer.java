package com.swd.ljdw.location.service.mq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.location.entity.dto.business.BluetoothOilStatTaskMsg;
import com.swd.ljdw.location.entity.dto.business.OilStatTaskMsg;
import com.swd.ljdw.location.entity.dto.comsumer.RemoteLbsWifiParseLog;
import com.swd.ljdw.location.feign.dto.MqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.*;
import org.apache.rocketmq.client.producer.selector.SelectMessageQueueByHash;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class MQProducer {
    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 普通消息
     ***/
    public SendResult send(String topic, String body) {
        try {
            return rocketMQTemplate.syncSend(topic, body);
        } catch (Exception e){
            log.error("MQProducer send error, topic:{}, body:{}", topic, body, e);
        }
        return null;
    }

    /***异步发送***/
    public void asyncSend(String topic, String body, SendCallback callback) {
        rocketMQTemplate.asyncSend(topic, body, callback);
    }

    /**
     * 顺序消息
     **/
    public void sendOrder(String topic, String body, String hash) {
        rocketMQTemplate.sendOneWayOrderly(topic, body, hash);
    }

    /**
     * 延迟消息+顺序消息,比如希望1秒之后吧消息发送到指定队列
     **/
    public SendResult sendDelayOrder(String topic, String body, String hash, int level) throws Exception {
        DefaultMQProducer producer = rocketMQTemplate.getProducer();
        producer.start();
        Message message = new Message(topic, body.getBytes());
        message.setDelayTimeLevel(level);
        SendResult result = producer.send(message, new SelectMessageQueueByHash(), hash);
        producer.shutdown();
        return result;
    }

    /**
     * 延迟消息
     ***/
    public SendResult sendDelay(String topic, String body, int level) {
        return rocketMQTemplate.syncSend(topic, MessageBuilder.withPayload(body).build(), 1000, level);
    }

    /**
     * 事务消息
     **/
    public SendResult sendTransaction(String topic, String body, TransactionListener listener) throws Exception{
        TransactionMQProducer producer = new TransactionMQProducer(topic);
        ExecutorService executorService = new ThreadPoolExecutor(5, 10, 100, TimeUnit.SECONDS, new ArrayBlockingQueue<>(2000));
        producer.setExecutorService(executorService);
        producer.setTransactionListener(listener);
        producer.start();
        Message message = new Message(topic, body.getBytes());
        SendResult result = producer.sendMessageInTransaction(message, null);
        producer.shutdown();
        return result;
    }

    public void sendDataToPositionArchiveQueue(String topic, String msg) {
        try {
            log.info("["+topic+"]"+msg);
            send(topic, msg);
        } catch (Exception e) {
            log.error("连接RocketMQ异常", e);
        }
    }

    public void sendPhonePositionMsg(String topic, String msg) {
        log.info("手机定位队列,消息内容={}", msg);
        try {
            send(topic, msg);
        } catch (Exception e) {
            log.error("连接RocketMQ异常{}", e.getMessage());
            throw new RuntimeException(e);
        }
    }
    
    public void sendOilStatTask(OilStatTaskMsg oilStatTaskMsg) {
        send(RocketMQConstant.TOPIC_OIL_STAT_TASK, JSON.toJSONString(oilStatTaskMsg));
    }

    public void sendBluetoothOilStatTask(BluetoothOilStatTaskMsg oilStatTaskMsg) {
        send(RocketMQConstant.TOPIC_BLUETOOTH_OIL_STAT_TASK, JSON.toJSONString(oilStatTaskMsg));
    }

    public void sendAddressParseLog(RemoteLbsWifiParseLog remoteLbsWifiParseLog) {
        send(RocketMQConstant.TOPIC_ADDRESS_PARSE, JSON.toJSONString(remoteLbsWifiParseLog));
    }

}
