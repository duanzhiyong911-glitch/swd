package com.swd.ljdw.location.consumer.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service("mqProducerService")
@Slf4j
public class MQProducerServiceImpl implements MQProducerService {

//	@Autowired
//	private AmqpTemplate amqpTemplateTerAlarm;
//	@Autowired
//	private AmqpTemplate amqpTemplateDownOrder;
//	@Autowired
//	private AmqpTemplate amqpTemplateTerTWPush;
//	@Autowired
//	private AmqpTemplate amqpTemplateEventBus;
//	@Autowired
//	private AmqpTemplate amqpTemplateVoiceTotalTime;
//	@Autowired
//	private AmqpTemplate amqpTemplateStatus;
//	@Autowired
//	private AmqpTemplate amqpTemplateUpOrder;
//	@Autowired
//	private AmqpTemplate amqpTemplateDelay;
//	@Autowired
//	private ConsistentHashingService consistentHashingService;
//
//	private static final ExecutorService EXECUTOR_SERVICE = new ThreadPoolExecutor(2, 2,
//			60, TimeUnit.SECONDS,
//			new LinkedBlockingDeque<>(200000), new ThreadPoolExecutor.AbortPolicy());
//
//	@Override
//	public void sendDataToAlarmQueue(GwPosition position) {
//		MqMsg mqMsg = new MqMsg();
//		mqMsg.setMsgId(MQConstant.QUEUE_ALARM_ID);
//		mqMsg.setData(position);
//    	String msg = JSONObject.toJSONString(mqMsg);
//    	LogUtil.info("发送报警队列,消息内容={}",msg);
//		try {
//			amqpTemplateTerAlarm.send(MQConstant.QUEUE_ALARM, new Message(msg.getBytes("UTF-8"), new MessageProperties()));
//		} catch (Exception e) {
//			LogUtil.error("发送报警队列,连接RocketMQ异常{}", e);
//		}
//	}
//
//	@Override
//	public void sendCmdToGatewayProtocal(TerControl terControl, String queueKey) {
//		MqMsg mqMsg = new MqMsg();
//		mqMsg.setMsgId(MQConstant.MQ_MSG_ID_CONTROL_TER);
//		mqMsg.setData(terControl);
//    	String msg = JSONObject.toJSONString(mqMsg);
//    	LogUtil.info("发送指令至协议解析模块,消息内容={}",msg);
//		try {
//			amqpTemplateDownOrder.send(queueKey, new Message(msg.getBytes("UTF-8"), new MessageProperties()));
//		} catch (Exception e) {
//			LogUtil.error("发送指令至协议解析模块,连接RocketMQ异常{}", e);
//		}
//	}
//
//	@Override
//	public void sendPunchDataToAlarmQueue(PunchRecord punchRecord) {
//		MqMsg mqMsg = new MqMsg();
//		mqMsg.setMsgId(MQConstant.QUEUE_PUNCH_ALARM_ID);
//		mqMsg.setData(punchRecord);
//		String msg = JSONObject.toJSONString(mqMsg);
//		log.info("发送上下班打卡报警队列,消息内容={}",msg);
//		try {
//			amqpTemplateTerAlarm.send(MQConstant.QUEUE_ALARM, new Message(msg.getBytes("UTF-8"), new MessageProperties()));
//		} catch (Exception e) {
//			log.error("发送上下班打卡报警队列,连接RocketMQ异常{}", e);
//		}
//	}
//	@Override
//	public void sendGpsDataToPushQueue(GwPosition position,Integer msgId) {
//		MqMsg mqMsg = new MqMsg();
//		mqMsg.setMsgId(msgId);
//		mqMsg.setData(position);
//		String msg = JSONObject.toJSONString(mqMsg);
//		LogUtil.info("台湾车辆推送GPS定位信息，发送队列,消息内容={}",msg);
//		try {
//			amqpTemplateTerTWPush.send(MQConstant.QUEUE_PUSH_TW, new Message(msg.getBytes("UTF-8"), new MessageProperties()));
//		} catch (Exception e) {
//			LogUtil.error("发送推送台湾GPS定位信息队列,连接RocketMQ异常{}", e);
//		}
//	}
//
//
//	@Override
//	public void sendDataToEventBus(EventBusMsgType eventBusMsgType, String msg) {
//		String routingKey = getEventBusRoutingKey(eventBusMsgType);
//		sendDataToEventBus(routingKey, msg);
//	}
//
//	@Override
//	public void sendDataToEventBus(EventBusMsgType eventBusMsgType, EventBusPlatform eventBusPlatform, String msg) {
//		String routingKey = getEventBusRoutingKey(eventBusMsgType, eventBusPlatform);
//		sendDataToEventBus(routingKey, msg);
//	}
//
//	@Override
//	public void sendVoiceMsg(Voice voice) {
//		MqMsg mqMsg = new MqMsg();
//		mqMsg.setMsgId(MQConstant.QUEUE_GENERAL_VOICE_ID);
//		mqMsg.setData(voice);
//		String msg = JSONObject.toJSONString(mqMsg);
//		LogUtil.info("扣除录音余额队列，消息内容={}", msg);
//		try {
//			amqpTemplateVoiceTotalTime.send(MQConstant.QUEUE_VOICE_TOTAL_TIME, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
//			amqpTemplateVoiceTotalTime.send(MQConstant.QUEUE_CLIENT_VOICE_TOTAL_TIME, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
//		} catch (Exception e) {
//			LogUtil.error("发送扣除录音余额队列，连接RocketMQ异常{}", e.getMessage());
//			throw new RuntimeException(e);
//		}
//	}
//
//	@Override
//	public void sendHDVoiceMsg(Voice voice) {
//		MqMsg mqMsg = new MqMsg();
//		mqMsg.setMsgId(MQConstant.QUEUE_HD_VOICE_ID);
//		mqMsg.setData(voice);
//		String msg = JSONObject.toJSONString(mqMsg);
//		LogUtil.info("扣除高清录音余额队列，消息内容={}", msg);
//		try {
//			amqpTemplateVoiceTotalTime.send(MQConstant.QUEUE_VOICE_TOTAL_TIME, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
//			amqpTemplateVoiceTotalTime.send(MQConstant.QUEUE_CLIENT_VOICE_TOTAL_TIME, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
//		} catch (Exception e) {
//			LogUtil.error("发送扣除高清录音余额队列，连接RocketMQ异常{}", e.getMessage());
//			throw new RuntimeException(e);
//		}
//	}
//
//	@Override
//	public void sendDataToQueue(String queueKey, String msg) {
//		try {
//			LogUtil.info("["+queueKey+"]"+msg);
//			amqpTemplateDownOrder.send(queueKey, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
//		} catch (Exception e) {
//			LogUtil.error("连接RocketMQ异常", e);
//		}
//	}
//
//	@Override
//	public void sendCmdReplyMsg(JSONObject data, String serNo) {
//		MqMsg mqMsgResp = new MqMsg();
//		mqMsgResp.setMsgId(MQConstant.MQ_MSG_ID_CONTROL_DOWN_RSP);
//		mqMsgResp.setSerNo(serNo);
//		mqMsgResp.setData(data);
//		String msg = JSONObject.toJSONString(mqMsgResp);
//		LogUtil.info("终端回复指令,消息内容={}", msg);
//		try {
//			amqpTemplateUpOrder.send(MQConstant.CMD_RESP_QUEUE, new Message(msg.getBytes("UTF-8"), new MessageProperties()));
//		} catch (Exception e) {
//			LogUtil.error("连接RocketMQ异常{}", e.getMessage());
//			throw new RuntimeException(e);
//		}
//	}
//
//	private void sendDataToEventBus(String routingKey, String msg) {
//		try {
//			LogUtil.info("["+routingKey+"]"+msg);
//			Message message = new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties());
//			EXECUTOR_SERVICE.execute(() -> amqpTemplateEventBus.send(routingKey, message));
//		} catch (Exception e) {
//			LogUtil.error("连接RocketMQ异常", e);
//		}
//	}
//
//	public static String getEventBusRoutingKey(EventBusMsgType eventBusMsgType) {
//		return getEventBusRoutingKey(eventBusMsgType, EventBusPlatform.ALL);
//	}
//
//	public static String getEventBusRoutingKey(EventBusMsgType eventBusMsgType, EventBusPlatform eventBusPlatform) {
//		return eventBusMsgType.getType() + "." + eventBusPlatform.getPlatform();
//	}
//
//	@Override
//	public void sendCarInfoMsg(CarInfoMsg carInfoMsg) {
//		MqMsg mqMsg = new MqMsg();
//		mqMsg.setMsgId(MQConstant.QUEUE_CAR_INFO_ID);
//		mqMsg.setData(carInfoMsg);
//		String msg = JSONObject.toJSONString(mqMsg);
//		LogUtil.info("车辆信息,消息内容={}", msg);
//		try {
//			amqpTemplateStatus.send(getRoutingKey(MQConstant.QUEUE_STATUS, carInfoMsg.getImei()), new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
//		} catch (Exception e) {
//			LogUtil.error("连接RocketMQ异常{}", e.getMessage());
//			throw new RuntimeException(e);
//		}
//	}
//
//	private String getRoutingKey(String oriRoutingKey, String id) {
//		return oriRoutingKey + consistentHashingService.getPartitionById(id);
//	}
//
//	@Override
//	public void sendDelayAccOffMsg(CarInfoChangeMsg carInfoChangeMsg) {
//		String msg = JSON.toJSONString(carInfoChangeMsg);
//		LogUtil.info("acc变更延迟消息队列,消息内容={}", msg);
//		try {
//			amqpTemplateDelay.send(RabbitQueueConfig.DELAY_30S_ACC_OFF_QUEUE_NAME,
//					new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
//		} catch (Exception e) {
//			LogUtil.error("连接RocketMQ异常{}", e.getMessage());
//			throw new RuntimeException(e);
//		}
//	}
}