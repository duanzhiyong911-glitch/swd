package com.swd.ljdw.device.service.mq;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.BluetoothEnableStatusDto;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.mq.CarLifeCycleEventDto;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.service.dataclean.SpeedDetailsAreArchivedTask;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.*;
import org.apache.rocketmq.client.producer.selector.SelectMessageQueueByHash;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.Objects;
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
	 * 普通消息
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
		org.apache.rocketmq.common.message.Message message = new org.apache.rocketmq.common.message.Message(topic, body.getBytes());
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
		org.apache.rocketmq.common.message.Message message = new org.apache.rocketmq.common.message.Message(topic, body.getBytes());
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
		org.apache.rocketmq.common.message.Message message = new org.apache.rocketmq.common.message.Message(topic, body.getBytes());
		SendResult result = producer.sendMessageInTransaction(message, null);
		producer.shutdown();
		return result;
	}

	public void sendCarRenewQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("连接RocketMQ异常", e);
		}
	}

	public void sendCarBusiness(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("连接RocketMQ异常", e);
		}
	}

	public void sendDataToQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("连接RocketMQ异常", e);
		}
	}

	public void sendDataToAppPushMsgQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("连接RocketMQ异常", e);
		}
	}

	/**
	 * 围栏变更消息队列
	 */
	public void sendDataToFenceChangeQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("连接RocketMQ异常", e);
		}
	}

	public void sendFuncPackDataToQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("发送套餐服务MQ-连接RocketMQ异常", e);
		}
	}

	public void sendOfflineMsg(CarDto carDto) {
		MqMsg<CarDto> mqMsg = new MqMsg<>();
		mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_TER_OFFLINE);
		mqMsg.setData(carDto);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("离线队列,消息内容={}", msg);
		try {
			send(RocketMQConstant.TOPIC_TERMINAL_MSG, msg);
		} catch (Exception e) {
			log.error("连接RocketMQ异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	public void sendDataToGatewayMsgQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("连接RocketMQ异常", e);
		}
	}

	public void sendDataToAlarmQueue(String topic, Position position) {
		String msg = JSONObject.toJSONString(position);
		log.info("发送报警队列,消息内容={}", msg);
		try {
			send(topic, msg);
		} catch (Exception e) {
			log.error("发送报警队列,连接RocketMQ异常", e);
		}
	}

	public void sendDataToClientServiceExtensionQueue(String topic, String msg) {
		try {
			log.info("C端服务延长消息:["+topic+"]"+ ",消息内容={}", msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("连接RocketMQ异常", e);
		}
	}

	public void sendCarLifeCycleEvent(CarLifeCycleEventDto carLifeCycleEvent) {
		String destination = RocketMQConstant.TOPIC_CAR_LIFE_CYCLE + StrUtil.COLON + carLifeCycleEvent.getType();
		try {
			String msg = JSON.toJSONString(carLifeCycleEvent);
			log.info("设备生命周期事件消息:["+destination+"]"+ ",消息内容={}", msg);
			send(destination, msg);
		} catch (Exception e) {
			log.error("连接RocketMQ异常", e);
		}
	}

	public void sendDataToPositionArchiveQueue(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("连接RocketMQ异常", e);
		}
	}

	public void sendPhonePositionMsg(String topic, String msg, String hash) {
		log.info("手机定位队列,消息内容={}", msg);
		try {
			sendOrder(topic, msg, hash);
		} catch (Exception e) {
			log.error("连接RocketMQ异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	public void sendDelayCarPreimportBatchDelete(Long batchId) {
		sendDelayAny(RocketMQConstant.TOPIC_CAR_PREIMPORT_BATCH_DELETE, Objects.toString(batchId), RocketMQConstant.BATCH_DELETE_SECONDS);
	}

	public void sendDelayCarPrerefillBatchDelete(Long batchId) {
		sendDelayAny(RocketMQConstant.TOPIC_CAR_PREREFILL_BATCH_DELETE, Objects.toString(batchId), RocketMQConstant.BATCH_DELETE_SECONDS);
	}

	public void sendDelayCarPreupgrateBatchDelete(Long batchId) {
		sendDelayAny(RocketMQConstant.TOPIC_CAR_PREUPGRADE_BATCH_DELETE, Objects.toString(batchId), RocketMQConstant.BATCH_DELETE_SECONDS);
	}

	public void sendCarTask(String topic, String msg) {
		try {
			log.info("["+topic+"]"+msg);
			send(topic, msg);
		} catch (Exception e) {
			log.error("连接RabbitMQ异常", e);
		}
	}

	public void sendWithDeliverTimeMs(String destination, String messageBody, Long deliverTimeMills) {
		rocketMQTemplate.syncSendDeliverTimeMills(destination, messageBody, deliverTimeMills);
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

	public void sendOpenSourceCarInfo(String msg) {
		log.info("唯普VIN插拔消息推送:[{}]", msg);
		try {
			send(RocketMQConstant.TOPIC_OPEN_SOURCE_CAR_INFO, msg);
		} catch (Exception e) {
			log.error("唯普VIN插拔消息-连接RocketMQ异常", e);
		}
	}

	public void sendOverSpeedDetailsTask(SpeedDetailsAreArchivedTask data) {
		String msg = JSON.toJSONString(data);
		log.info("超速报警详单归档任务,消息内容=[{}]", msg);
		try {
			send(RocketMQConstant.TOPIC_SPEEDING_DETAILS_RECORD, msg);
		} catch (Exception e) {
			log.error("超速报警详单归档任务-连接RocketMQ异常", e);
		}
	}

	public void sendOverSpeedDetailsDataCleanTask(SpeedDetailsAreArchivedTask data) {
		String msg = JSON.toJSONString(data);
		log.info("超速报警详单数据清洗归档任务,消息内容=[{}]", msg);
		try {
			send(RocketMQConstant.TOPIC_SPEEDING_DETAILS_DATA_CLEAN, msg);
		} catch (Exception e) {
			log.error("超速报警详单数据清洗归档任务-连接RocketMQ异常", e);
		}
	}

	public void sendUpdateBluetoothEnableStatusMsg(BluetoothEnableStatusDto bluetoothEnableStatusDto) {
		try {
			log.info("sendUpdateBluetoothEnableStatusMsg, data: [{}]", JSON.toJSONString(bluetoothEnableStatusDto));
			send(RocketMQConstant.TOPIC_UPDATE_BLUETOOTH_ENABLE_STATUS, JSON.toJSONString(bluetoothEnableStatusDto));
		} catch (Exception e) {
			log.error("sendUpdateBluetoothEnableStatusMsg error, caused by", e);
		}
	}

}