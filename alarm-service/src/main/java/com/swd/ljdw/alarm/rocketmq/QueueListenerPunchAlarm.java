package com.swd.ljdw.alarm.rocketmq;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.service.CarAlarmHandleService;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_PUNCH_ALARM, consumerGroup = RocketMQConstant.GROUP_PUNCH_ALARM)
public class QueueListenerPunchAlarm implements RocketMQListener<String> {

	@Autowired
	private CarAlarmHandleService carAlarmHandleService;

	@Override
	public void onMessage(String respMsg) {
		log.info("收到上下班打卡信息={}", respMsg);
		RemotePunchRecordDto punchRecord = JSONObject.parseObject(respMsg, RemotePunchRecordDto.class);
		carAlarmHandleService.punchHandleAlarm(punchRecord);
	}

}
