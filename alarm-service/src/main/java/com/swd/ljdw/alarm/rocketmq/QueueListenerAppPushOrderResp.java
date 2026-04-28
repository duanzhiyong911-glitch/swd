package com.swd.ljdw.alarm.rocketmq;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.entity.dto.mid.UserMsgPush;
import com.swd.ljdw.alarm.service.AppPushService;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_APP_PUSH_ORDER_RESP, consumerGroup = RocketMQConstant.GROUP_APP_PUSH_ORDER_RESP)
public class QueueListenerAppPushOrderResp implements RocketMQListener<String> {
	@Autowired
	private AppPushService appPushService;

	@Override
	public void onMessage(String respMsg) {
		log.info("收到指令结果推送消息={}", respMsg);
		UserMsgPush userMsg= JSONObject.parseObject(respMsg, UserMsgPush.class);
		appPushService.handlePushOrderResponse(userMsg);
	}

}