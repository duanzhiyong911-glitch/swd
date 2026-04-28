package com.swd.ljdw.general.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.general.entity.websocket.WebsocketClearDto;
import com.swd.ljdw.general.util.websocket.WebSocketUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_WEBSOCKET_CLEAR,
		consumerGroup = RocketMQConstant.GROUP_WEBSOCKET_CLEAR,
		messageModel = MessageModel.BROADCASTING)
public class QueueListenerWebsocketClear implements RocketMQListener<String> {
	
	@Override
	public void onMessage(String respMsg) {
		try {
			log.info("收到删除session消息={}", respMsg);
			WebsocketClearDto clearDto = JSON.parseObject(respMsg,WebsocketClearDto.class);
			WebSocketUtils.removeSession(clearDto.getEntId(), clearDto.getSceneType(), clearDto.getSessionId());
		} catch (Exception e) {
			log.error("清除session MQ消费异常 respMsg：{}", respMsg, e);
		}
	}
	
}
