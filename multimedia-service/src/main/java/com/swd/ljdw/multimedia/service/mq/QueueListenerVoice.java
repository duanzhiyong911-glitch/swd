package com.swd.ljdw.multimedia.service.mq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.multimedia.constant.MQConstant;
import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.service.VoiceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * @author admin
 */
//@Service(QueueListenerVoice.BEAN_NAME)
//@Slf4j
//public class QueueListenerVoice implements MessageListener {
//	public static final String BEAN_NAME = "queueListenerVoice";
//
//	@Autowired
//	private VoiceService voiceService;
//
//	@Override
//	public void onMessage(Message msg) {
//		try {
//			String respMsg = new String(msg.getBody(), StandardCharsets.UTF_8);
//			MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
//			int msgId = mqMsg.getMsgId();
//			if (MQConstant.QUEUE_VOICE_ID == msgId) {
//				Voice voice = JSONObject.parseObject(mqMsg.getData().toString(), Voice.class);
//				log.info("收到网关录音数据voiceId={}", voice.getVoiceId());
//				voiceService.gatewayVoiceInsert(voice);
//			} else if (MQConstant.QUEUE_VOICE_CHUNK_ID == msgId) {
//				Voice voice = JSONObject.parseObject(mqMsg.getData().toString(), Voice.class);
//				log.info("收到网关录音数据imei={} temFileName={}", voice.getImei(), voice.getVoiceId());
//				voiceService.saveVoiceChunk(voice);
//			} else if (MQConstant.QUEUE_VOICE_CHUNK_UPLOAD_FINISHED_ID == msgId) {
//				Voice voice = JSONObject.parseObject(mqMsg.getData().toString(), Voice.class);
//				log.info("收到网关录音上传完成消息imei={} temFileName={}", voice.getImei(), voice.getVoiceId());
//				voiceService.gatewayVoiceChunkInsert(voice);
//			}
//		} catch (Exception e) {
//			log.error("MQ消费异常", e);
//		}
//	}
//
//}
