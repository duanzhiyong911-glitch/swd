package com.swd.ljdw.alarm.rocketmq;

import com.alibaba.fastjson.JSONArray;
import com.swd.ljdw.alarm.entity.dto.mq.CarAlarmDto;
import com.swd.ljdw.alarm.service.PushService;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

//@Slf4j
//@Component
//@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_EMAIL_PUSH_ALARM, consumerGroup = RocketMQConstant.GROUP_EMAIL_PUSH_ALARM)
//public class QueueListenerEmailPushAlarm implements RocketMQListener<String> {
//	@Autowired
//    private PushService pushService;
//
//	@Override
//	public void onMessage(String respMsg) {
//		log.info("收到邮件推送告警消息={}", respMsg);
//		//告警消息的邮件推送
//		List<CarAlarmDto> carAlarms=JSONArray.parseArray(respMsg, CarAlarmDto.class);
//		pushService.handlePushEmail(carAlarms);
//		log.info("处理告警邮件消息数量：{}", carAlarms.size());
//	}
//
//}