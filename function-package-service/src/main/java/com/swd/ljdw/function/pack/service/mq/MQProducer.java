package com.swd.ljdw.function.pack.service.mq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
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

	ExecutorService executorService = new ThreadPoolExecutor(5, 10, 100, TimeUnit.SECONDS, new ArrayBlockingQueue<>(2000));

	/**
	 * 同步发送普通消息
	 ***/
	public SendResult send(String topic, String body) {
		return rocketMQTemplate.syncSend(topic, body);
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
	 * 延迟消息+顺序消息,比如希望1秒之后吧消息发送到指定队列,固定时间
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
	 * 延迟消息+顺序消息,比如希望1秒之后吧消息发送到指定队列，任意时间
	 **/
	public SendResult sendDelayOrderAny(String topic, String body, String hash, int seconds) throws Exception {
		DefaultMQProducer producer = rocketMQTemplate.getProducer();
		producer.start();
		Message message = new Message(topic, body.getBytes());
		message.setDelayTimeSec(seconds);
		SendResult result = producer.send(message, new SelectMessageQueueByHash(), hash);
		producer.shutdown();
		return result;
	}

	/**
	 * 延迟消息-固定时间
	 ***/
	public SendResult sendDelay(String topic, String body, int level) {
		return rocketMQTemplate.syncSend(topic, MessageBuilder.withPayload(body).build(), 1000, level);
	}

	/**
	 * 延迟消息任意时间
	 * seconds:秒
	 */
	public SendResult sendDelayAny(String topic, String body, int seconds) {
		return rocketMQTemplate.syncSendDelayTimeSeconds(topic, body, seconds);
	}

	/**
	 * 事务消息
	 **/
	public SendResult sendTransaction(String topic, String body, TransactionListener listener) throws Exception {
		TransactionMQProducer producer = new TransactionMQProducer(topic);
		producer.setExecutorService(executorService);
		producer.setTransactionListener(listener);
		producer.start();
		Message message = new Message(topic, body.getBytes());
		SendResult result = producer.sendMessageInTransaction(message, null);
		producer.shutdown();
		return result;
	}

	public void sendOrderProfitToQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("C端APP-连接RocketMQ异常", e);
		}
	}

	public void sendOrderExpireToQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			sendDelayAny(topic, msg, 900);
		} catch (Exception e) {
			log.error("C端APP-连接RocketMQ异常", e);
		}
	}

	public void sendEndowPackageToQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("C端APP-连接RocketMQ异常", e);
		}
	}

	public void sendSubscribeSimCardQueue(String topic, String msg) {
		try {
			log.info("订阅国际卡C套餐队列，消息内容={}", msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("订阅国际卡C套餐队列，连接RocketMQ异常", e);
		}
	}

	public void sendPackageGiveawayOrderExpireToQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]套餐赠送消息下发成功 "+msg);
			sendDelayAny(topic, msg, 900);
		} catch (Exception e) {
			log.error("C端APP-连接RocketMQ异常", e);
			log.error("套餐赠送消息下发成功",e);
		}
	}

	public void sendSyncCarJoinMsg(SyncCarJoinMsg data) {
		String msg = JSON.toJSONString(data);
		log.info("设备表同步消息:[{}]", msg);
		try {
			send(RocketMQConstant.TOPIC_SYNC_CAR_JOIN, msg);
		} catch (Exception e) {
			log.error("设备表同步消息-连接RocketMQ异常", e);
		}
	}

}