package com.swd.ljdw.alarm.rocketmq;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.AlarmDeterminationService;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_ALARM_DETERMINATION,
		consumerGroup = RocketMQConstant.GROUP_ALARM_DETERMINATION,
		consumeThreadNumber = 64,
		consumeMode = ConsumeMode.ORDERLY)
public class QueueListenerAlarmDetermination implements RocketMQListener<String> {

	@Autowired
	private AlarmDeterminationService alarmDeterminationService;
	
	@Override
	public void onMessage(String respMsg) {
		log.info("收到网关告警判定数据={}", respMsg);
		PositionDto position = JSONObject.parseObject(respMsg, PositionDto.class);
		alarmDeterminationService.alarmDetermination(position);
	}
	
}
