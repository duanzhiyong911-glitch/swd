package com.swd.ljdw.alarm.rocketmq;

import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.service.AppPushService;
import com.swd.ljdw.alarm.util.JacksonUtils;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

//@Slf4j
//@Component
//@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_APP_PUSH_ALARM, consumerGroup = RocketMQConstant.GROUP_APP_PUSH_ALARM)
//public class QueueListenerAppPushAlarm implements RocketMQListener<String> {
//	@Autowired
//    private AppPushService appPushService;
//
//	@Override
//	public void onMessage(String respMsg) {
//		log.info("收到APP推送告警消息={}", respMsg);
//		List<CarAlarm> carAlarms= JacksonUtils.getJsonToList(respMsg, CarAlarm.class);
//		appPushService.handlePush(carAlarms);
//	}
//
//}
