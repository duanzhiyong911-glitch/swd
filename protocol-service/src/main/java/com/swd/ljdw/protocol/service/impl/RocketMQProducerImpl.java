package com.swd.ljdw.protocol.service.impl;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.Tracer;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.config.threadPool.CustomThreadPoolBuilder;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MQConstant;
import com.swd.ljdw.protocol.constant.RocketConstant;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.pojo.Scanner;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachDataMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.FtpUploadMsg;
import com.swd.ljdw.protocol.service.*;
import com.swd.ljdw.protocol.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.MessageQueueSelector;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.selector.SelectMessageQueueByHash;
import org.apache.rocketmq.common.message.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Service(RocketMQProducerImpl.RESOURCE)
public class RocketMQProducerImpl implements MQProducer {

    public static final String RESOURCE = "rocketMQProducer";

	@Autowired
	private DefaultMQProducer defaultMQProducer;

	private final MessageQueueSelector messageQueueSelector = new SelectMessageQueueByHash();

	@Autowired
	private PositionRedisService positionRedisService;

	@Autowired
	private TerminalCacheService terminalCacheService;

	@Autowired
	private List<PositionTransferService> positionTransferServiceList;

	@Autowired
	private AdaptiveTimeZonesServices adaptiveTimeZonesServices;

	/**
	 * 定位信息转换map
	 */
	private Map<Integer,PositionTransferService> positionTransferServiceMap;

	/**
	 * 单独线程池处理定位消息发送
	 */
	private static final ThreadPoolTaskExecutor EXECUTOR_SERVICE = CustomThreadPoolBuilder.buildThreadPool(
			8, 32, 100000, "topicGatewayPositionThreadPool",
			new ThreadPoolExecutor.AbortPolicy()
			);

	@PostConstruct
	private void postConstruct() {
		initPositionTransferServiceMap();
	}

	private void initPositionTransferServiceMap() {
		if (CollectionUtils.isEmpty(positionTransferServiceList)) {
			positionTransferServiceMap = Collections.emptyMap();
			return;
		}

		Map<Integer,PositionTransferService> tempMap = new HashMap<>(positionTransferServiceList.size());
		for (PositionTransferService positionTransferService : positionTransferServiceList) {
			int supportPointType = positionTransferService.supportPointType();
			PositionTransferService usedPositionTransferService = tempMap.putIfAbsent(supportPointType, positionTransferService);
			if (Objects.nonNull(usedPositionTransferService)) {
				log.warn("定位类型{}转换存在不同转换处理：已使用{}，未使用{}", supportPointType, usedPositionTransferService, positionTransferService);
			}
		}
		positionTransferServiceMap = Collections.unmodifiableMap(tempMap);
	}

	@Override
	public void sendMergeVoiceMsg(Voice voice) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_MERGE_VOICE_ID);
		mqMsg.setData(voice);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("录音合并队列,消息内容={}", getVoiceLogMsg(mqMsg));
		try {
			sendOrder(RocketConstant.TOPIC_MERGE_QUEUE_VOICE, msg, voice.getImei());
		} catch (Exception e) {
			log.error("录音合并队列 连接RabbitMQ异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendMergeVoiceEvent(Voice voice) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_MERGE_VOICE_EVENT_ID);
		mqMsg.setData(voice);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("录音合并事件,消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_MERGE_QUEUE_VOICE, msg, voice.getImei());
		} catch (Exception e) {
			log.error("连接RabbitMQ异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendPositionMsg(Position position) {
		//上一个定位点
		PositionLatitude positionLatitude = positionRedisService.getPrePositionLatitude(position.getImei());
		//校验  不符合的点过滤
		boolean b = positionValidate(position);
		if (!b){
			return;
		}
		Boolean aBoolean = transferAndValidate(positionLatitude, position);
		// G11L包含防干扰报警时，不返回
		if (!aBoolean && !position.getAlarmSet().contains(AlarmTypeConstant.ALARM_TYPE_JAMMER_SIGNAL_ALERT)){
			return;
		}
		position.setPositionLatitude(positionLatitude);
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_POSITION_MSGID);
		mqMsg.setData(position);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("定位队列,消息内容={}", msg);
		try {
			EXECUTOR_SERVICE.execute(() -> sendOrder(RocketConstant.TOPIC_GATEWAY_POSITION, msg, position.getImei()));
			this.updatePosition(positionLatitude,position);
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendBluetoothPositionMsg(Position position) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_POSITION_MSGID);
		mqMsg.setData(position);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("定位队列,消息内容={}", msg);
		try {
			EXECUTOR_SERVICE.execute(() -> sendOrder(RocketConstant.TOPIC_GATEWAY_POSITION_BLUETOOTH, msg, position.getImei()));
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}


	@Override
	public void sendStatusMsg(TerminalStatus terStatus) {
		MqMsg mqMsg = new MqMsg();
		try {
			PositionLatitude positionLatitude = positionRedisService.getPrePositionLatitude(terStatus.getImei());
			terStatus.setPositionLatitude(positionLatitude);
			mqMsg.setMsgId(MQConstant.QUEUE_STATUS_ID);
			mqMsg.setData(terStatus);
			String msg = JSONObject.toJSONString(mqMsg);
			if(StringUtil.isNotBlank(terStatus.getIccid())) {
				log.info("状态队列，包含ICCID，消息内容={}", msg);
			}else {
				log.info("状态队列，消息内容={}", msg);
			}
			EXECUTOR_SERVICE.execute(() -> sendOrder(RocketConstant.TOPIC_GATEWAY_POSITION, msg, terStatus.getImei()));
			if(StringUtil.isNotBlank(terStatus.getIccid())) {
				sendOrder(RocketConstant.TOPIC_GATEWAY_STATUS, msg, terStatus.getImei());
			}
			sendP2heartbeat(terStatus);
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	private void sendP2heartbeat(TerminalStatus terStatus) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_P2_ID);
		mqMsg.setData(terStatus);
		String msg = JSONObject.toJSONString(mqMsg);
		if(StringUtil.isNotEmpty(terStatus.getMovingStatus()) || StringUtil.isNotEmpty(terStatus.getMovingTime())) {
			log.info("状态队列，p2心跳包，消息内容={}", msg);
		}else {
			return;
		}
		sendOrder(RocketConstant.TOPIC_GATEWAY_STATUS, msg, terStatus.getImei());
	}

	@Override
	public void sendVoiceMsg(Voice voice) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_VOICE_ID);
		mqMsg.setData(voice);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("录音队列,消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_GATEWAY_VOICE, msg, voice.getImei());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendPictureMsg(Multimedia multimedia) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_PICTURE_ID);
		mqMsg.setData(multimedia);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("多媒体队列,消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_GATEWAY_PICTURE, msg, multimedia.getImei());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendActiveMsg(Terminal terminal) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_ACTIVE_MSGID);
		mqMsg.setData(terminal);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("激活队列，消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_TERMINAL_MSG, msg, terminal.getImei());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendOnlineMsg(Terminal terminal) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_ONLINE_MSGID);
		mqMsg.setData(terminal);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("上线队列,消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_TERMINAL_MSG, msg, terminal.getImei());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}


	@Override
	public void sendGatewayTransferMsg(Terminal terminal, String oldCmdQueue) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.MQ_MSG_ID_GATEWAY_TRANSFER);
		mqMsg.setData(terminal);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("网关转移通知,消息内容={}", msg);
		try {
			send(oldCmdQueue, msg);
		} catch (Exception e) {
			log.error("网关转移通知：发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendOfflineMsg(Terminal terminal) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_OFFLINE_MSGID);
		mqMsg.setData(terminal);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("注销离线队列,消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_TERMINAL_MSG, msg, terminal.getImei());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendCmdDownResult(JSONObject data, String serNo, Integer messageId) {
		MqMsg mqMsgResp = new MqMsg();
		mqMsgResp.setMsgId(messageId);
		mqMsgResp.setSerNo(serNo);
		mqMsgResp.setData(data);
		String msg = JSONObject.toJSONString(mqMsgResp);
		log.info("指令下发结果,消息内容={}", msg);
		try {
			send(RocketConstant.TOPIC_ORDER_RESPONSE, msg);
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendCmdReplyMsg(JSONObject data, String serNo) {
		MqMsg mqMsgResp = new MqMsg();
		mqMsgResp.setMsgId(MQConstant.MQ_MSG_ID_CONTROL_DOWN_RSP);
		mqMsgResp.setSerNo(serNo);
		mqMsgResp.setData(data);
		String msg = JSONObject.toJSONString(mqMsgResp);
		log.info("终端回复指令,消息内容={}", msg);
		try {
			send(RocketConstant.TOPIC_ORDER_RESPONSE, msg);
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendScannerMsg(Scanner scannerMsg) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_SCANNER_ID);
		mqMsg.setData(scannerMsg);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("扫描枪队列，消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_GATEWAY_SCANNER, msg, scannerMsg.getImei());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendBatchPositionMsg(List<Position> positionList) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_BATCH_POSITION_MSGID);
		List<Position> sendPositionList = new ArrayList<>();
		try {
			for (Position position : positionList) {
				PositionLatitude positionLatitude = positionRedisService.getPrePositionLatitude(position.getImei());
				//校验  不符合的点过滤
				boolean b = positionValidate(position);
				if (!b){
					continue;
				}
				Boolean aBoolean = transferAndValidate(positionLatitude, position);
				if (!aBoolean){
					continue;
				}
				position.setPositionLatitude(positionLatitude);
				updatePosition(positionLatitude,position);
				sendPositionList.add(position);
			}
			if (sendPositionList.size() == 0){
				log.info("批量微信信息数据过滤后为0,返回");
				return;
			}
			String imei = Optional.ofNullable(sendPositionList)
					.map(list -> list.get(0))
					.map(Position::getImei)
					.orElseThrow(() -> new IllegalArgumentException("批量位置信息缺失imei"));
			mqMsg.setData(sendPositionList);
			String msg = JSONObject.toJSONString(mqMsg);
			log.info("定位队列,消息内容={}", msg);
			sendOrder(RocketConstant.TOPIC_GATEWAY_POSITION, msg, imei);
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendFileBatchMsg(AttachBatchInfoMsg attachBatchMsg) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_BATCH);
		mqMsg.setData(attachBatchMsg);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("文件批次信息,消息内容={}", msg);
		try {
			send(RocketConstant.TOPIC_GATEWAY_FILE, msg);
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendFileDataMsg(AttachDataMsg attachDataMsg) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_DATA);
		mqMsg.setData(attachDataMsg);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("文件数据信息,消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_GATEWAY_FILE, msg, attachDataMsg.getFileName());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendFileUploadFinishedMsg(AttachFileUploadFinishedMsg attachFileInfoMsg) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_UPLOAD_FINISHED);
		mqMsg.setData(attachFileInfoMsg);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("文件上传完成信息,消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_GATEWAY_FILE, msg, attachFileInfoMsg.getFileName());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendCmdToGatewayProtocol(TerControl terControl, String queueKey) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.MQ_MSG_ID_CONTROL_TER);
		mqMsg.setData(terControl);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("发送指令至协议解析模块,消息内容={}",msg);
		try {
			send(queueKey, msg);
		} catch (Exception e) {
			log.error("发送指令至协议解析模块,发送MQ消息异常", e);
		}
	}

	@Override
	public void sendFileChunkMsg(AttachFileChunkMsg attachFileChunkMsg) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_CHUNK);
		mqMsg.setData(attachFileChunkMsg);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("文件数据信息,消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_GATEWAY_FILE, msg, attachFileChunkMsg.getFileName());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendFileChunkUploadFinishedMsg(AttachFileChunkUploadFinishedMsg attachFileInfoMsg) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_CHUNK_UPLOAD_FINISHED);
		mqMsg.setData(attachFileInfoMsg);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("文件上传完成信息,消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_GATEWAY_FILE, msg, attachFileInfoMsg.getFileName());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendVoiceChunkMsg(Voice voice) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_VOICE_CHUNK_ID);
		mqMsg.setData(voice);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("录音数据队列,消息内容={}", getVoiceLogMsg(mqMsg));
		try {
			sendOrder(RocketConstant.TOPIC_GATEWAY_VOICE, msg, voice.getImei());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendVoiceChunkUploadFinishedMsg(Voice voice) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_VOICE_CHUNK_UPLOAD_FINISHED_ID);
		mqMsg.setData(voice);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("录音数据上传完成队列,消息内容={}", getVoiceLogMsg(mqMsg));
		try {
			sendOrder(RocketConstant.TOPIC_GATEWAY_VOICE, msg, voice.getImei());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendCarInfoMsg(CarInfoMsg carInfoMsg) {
		MqMsg mqMsg = new MqMsg();
		mqMsg.setMsgId(MQConstant.QUEUE_CAR_INFO_ID);
		mqMsg.setData(carInfoMsg);
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("车辆信息,消息内容={}", msg);
		try {
			sendOrder(RocketConstant.TOPIC_OPEN_CAR_INFO, msg, carInfoMsg.getImei());
		} catch (Exception e) {
			log.error("发送MQ消息异常{}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void sendDelayCmd(MqMsg mqMsg, String routingKey) {
		String msg = JSONObject.toJSONString(mqMsg);
		log.info("发送延迟指令,消息内容={}",msg);
		try {
			send(routingKey, msg);
		} catch (Exception e) {
			log.error("发送延迟指令,发送MQ消息异常", e);
		}
	}

	@Override
	public void sendPunchMsg(PunchMsg punchMsg) {
		String msg = JSONObject.toJSONString(punchMsg);
		log.info("发送打卡信息,消息内容={}",msg);
		try {
			send(RocketConstant.TOPIC_RFID_PUNCH, msg);
		} catch (Exception e) {
			log.error("发送打卡信息,发送MQ消息异常", e);
		}
	}
	
	@Override
	public void sendVideoUploadFinishedMsg(FtpUploadMsg msg) {
		if (msg == null) {
			log.debug("视频上传完成信息,消息内容为空");
			return;
		}
		log.debug("视频上传完成信息,消息内容={}", msg);
		MqMsg mqMsg = new MqMsg();
		mqMsg.setData(msg);
		mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_VIDEO_UPLOAD_FINISHED);
		mqMsg.setSendTime(System.currentTimeMillis());
		send(RocketConstant.TOPIC_GATEWAY_FILE_UPLOAD_FINISHED, JSONObject.toJSONString(mqMsg));
	}

	private String getVoiceLogMsg(MqMsg mqMsg) {
		((Voice) mqMsg.getData()).setVoiceContent(null);
		return JSON.toJSONString(mqMsg);
	}


	/**
	 * 顺序消息
	 */
	private void sendOrder(String topic, String body, String hash) {
		sendOrder(topic, null, body, hash);
	}

	private void sendOrder(String topic, String tags, String body, String hash) {
		log.info("sendOrder. topic:{}, tags:{}, body:{}, hash:{}", topic, tags, body, hash);
		Message msg = getMessage(topic, tags, body);
        Entry entry = null;
		try {
            entry = SphU.entry(RESOURCE);
            defaultMQProducer.sendOneway(msg, messageQueueSelector, hash);
		} catch (Throwable e) {
            if (!BlockException.isBlockException(e) && !(e instanceof InterruptedException)) {
			    log.error("sendOrder failed. topic:{}, tags:{}, body:{}, hash:{}", topic, tags, body, hash);
                Tracer.trace(e);
            }
            throw new RuntimeException(e);
        } finally {
            if (entry != null) {
                entry.exit();
            }
        }
	}

	/**
	 * 普通消息
	 */
	private SendResult send(String topic, String body) {
		return send(topic, null, body);
	}
	private SendResult send(String topic, String tags, String body) {
		log.info("send. topic:{}, tags:{}, body:{}", topic, tags, body);
		Message msg = getMessage(topic, tags, body);
        Entry entry = null;
        try {
            entry = SphU.entry(RESOURCE);
			return defaultMQProducer.send(msg);
		} catch (Throwable e) {
            if (!BlockException.isBlockException(e) && !(e instanceof InterruptedException)) {
			    log.error("send failed. topic:{}, tags:{}, body:{}", topic, tags, body,e);
                Tracer.trace(e);
            }
            return null;
        } finally {
            if (entry != null) {
                entry.exit();
            }
        }
	}

	private static Message getMessage(String topic, String tags, String body) {
		Message msg = new Message(topic, tags, body.getBytes(StandardCharsets.UTF_8));
		msg.putUserProperty("contentType", "text/plain");
		return msg;
	}

	private void updatePosition(PositionLatitude positionLatitude, Position position) {
		if (positionLatitude == null){
			positionRedisService.modifyLatestPosition(position);
			return;
		}
		//当前定位时间小于前一次定位时间，补传数据
		Long intervalSec = (position.getLongTime() - positionLatitude.getLongTime()) / 1000;
		if (intervalSec >= 0){
			positionRedisService.modifyLatestPosition(position);
		}
	}

	private boolean positionValidate(Position position) {
		try {
			if (position != null && position.getPointType() != null && position.getPointType().equals(LocationEumDef.POINT_TYPE_GPS) && position.getLon() != null && position.getLat() != null) {
				if (position.getLon() == 0 || position.getLat() == 0) {
					log.warn("数据校验经纬度异常=【{}】", position);
					return false;
				}
			}

			// 自适应时区
			if (adaptiveTimeZonesServices.isFilterPos(position)){
				return true;
			}
			long currentTime = System.currentTimeMillis();
			//时间有效性的校验，向后、向前偏移超出设定则丢弃
			long intervalMin = (currentTime - position.getLongTime()) / 60000;
			if (intervalMin > LocationEumDef.POSITION_BACK_OFFSET_MIN || intervalMin * -1 > LocationEumDef.POSITION_FOREWORD_OFFSET_MIN) {
				log.warn("数据校验时间异常currentTime：{},intervalMin:{},position:【{}】", currentTime,intervalMin, position);
				return false;
			}
			// 新设备才有此redis值，旧设备没有也不影响此需求
			Date activeTime = terminalCacheService.getActiveTimeByImei(position.getImei());
			if (Objects.nonNull(activeTime)) {
				Long activeLongTime = activeTime.getTime();
				if (activeLongTime - position.getLongTime() > LocationEumDef.FIRST_POSITION_DELAY_MIN * 60 * 1000) {
					log.warn("丢弃补传激活前的数据【{}】", position);
					return false;
				}
			}
			return true;
		} catch (Exception e) {
			log.warn("校验异常", e);
			return false;
		}
	}

	private Boolean transferAndValidate(PositionLatitude positionLatitude, Position pos) {
		Position position = transfer(positionLatitude, pos);
		if (Objects.isNull(position)) {
			return false;
		}
		return true;
	}

	private Position transfer(PositionLatitude positionLatitude, Position position) {
		PositionTransferService positionTransferService = positionTransferServiceMap.get(position.getPointType());
		if (Objects.isNull(positionTransferService)) {
			log.warn("imei={},暂不处理的定位类型={}，原始数据={}", position.getImei(), position.getPointType(), position);
			return null;
		}
		return positionTransferService.transfer(positionLatitude, position);
	}
}