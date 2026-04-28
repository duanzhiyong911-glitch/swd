package com.swd.ljdw.alarm.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.CarAlarmHandleService;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_ALARM, consumerGroup = RocketMQConstant.GROUP_ALARM)
public class QueueListenerAlarm implements RocketMQListener<String> {

	@Autowired
	private CarAlarmHandleService carAlarmHandleService;


	@Override
	public void onMessage(String respMsg) {
		log.info("QueueListenerAlarm onMessage 收到网关车辆告警={}", respMsg);
		PositionDto position=JSON.parseObject(respMsg, PositionDto.class);
		carAlarmHandleService.handleAlarm(position);
	}

}
