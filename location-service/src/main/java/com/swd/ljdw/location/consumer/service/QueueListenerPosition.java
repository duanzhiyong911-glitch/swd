//package com.swd.ljdw.location.consumer.service;
//
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONArray;
//import com.alibaba.fastjson.JSONObject;
//import com.swd.ljdw.commons.constant.MqMsgIdConstant;
//import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
//import com.swd.ljdw.location.entity.dto.comsumer.TerminalStatus;
//import com.swd.ljdw.location.feign.dto.MqMsg;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.amqp.core.Message;
//import org.springframework.amqp.core.MessageListener;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service(QueueListenerPosition.BEAN_NAME)
//@Slf4j
//public class QueueListenerPosition implements MessageListener {
//	public static final String BEAN_NAME = "queueListenerPosition";
//
//	@Autowired
//	private GwPositionService positionService;
//
//	@Override
//	public void onMessage(Message msg) {
//		String respMsg = "";
//		try {
//			respMsg = new String(msg.getBody(), "UTF-8");
//			MqMsg mqMsg = JSON.parseObject(respMsg,MqMsg.class);
//			int msgId = mqMsg.getMsgId();
//			if (MqMsgIdConstant.QUEUE_POSITION_ID == msgId) {
//				log.info("收到网关定位数据={}", respMsg);
//				GwPosition position = JSONObject.parseObject(mqMsg.getData().toString(), GwPosition.class);
//				positionService.positionHandle(position);
//
//			}else if (MqMsgIdConstant.QUEUE_STATUS_ID == msgId) {
//				log.info("QueueListenerPosition 收到网关状态数据={}", respMsg);
//				TerminalStatus terStatus = JSONObject.parseObject(mqMsg.getData().toString(), TerminalStatus.class);
//				positionService.statusHandle(terStatus);
//
//			} else if (MqMsgIdConstant.QUEUE_BATCH_POSITION_MSG_ID == msgId) {
//				log.info("收到网关批量定位数据={}", respMsg);
//				List<GwPosition> positionList = JSONArray.parseArray(mqMsg.getData().toString(), GwPosition.class);
//				positionService.batchPositionHandle(positionList);
//
//			}else {
//				log.info("QueueListenerPosition 未知ID类型，内容为[{}]", respMsg);
//			}
//		} catch (Exception e) {
//			log.error("QueueListenerPosition 数据{}，MQ消费异常{}", respMsg, e);
//		}
//	}
//
//}
