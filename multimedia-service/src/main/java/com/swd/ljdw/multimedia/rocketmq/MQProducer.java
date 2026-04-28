package com.swd.ljdw.multimedia.rocketmq;

import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.*;
import org.apache.rocketmq.client.producer.selector.SelectMessageQueueByHash;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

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
        SendResult result = rocketMQTemplate.syncSend(topic, body);
        return result;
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

    public void sendDataToQueue(String topic, String msg) {
        try {
            log.info("["+topic+"]"+msg);
            send(topic, msg);
        } catch (Exception e) {
            log.error("连接RocketMQ异常", e);
        }
    }

    public void sendVoiceLogToQueue(String topic, String msg) {
        try {
            log.info("["+topic+"]"+msg);
            send(topic, msg);
        } catch (Exception e) {
            log.error("C端APP-连接RocketMQ异常", e);
        }
    }

    public void sendVoiceDownloadTask(String msg) {
        try {
            send(RocketMQConstant.TOPIC_VOICE_DOWNLOAD_TASK, msg);
        } catch (Exception e) {
            log.error("连接RabbitMQ异常", e);
        }
    }
    
    public void sendDelayQueue(String topic, String msg, int delaySeconds) {
        try {
            rocketMQTemplate.syncSendDelayTimeSeconds(topic, msg, delaySeconds);
        } catch (Exception e) {
            log.error("连接RabbitMQ异常", e);
        }
    }
}
