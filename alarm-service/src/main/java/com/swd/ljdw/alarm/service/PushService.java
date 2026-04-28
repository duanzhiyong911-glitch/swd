package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mq.*;

import java.util.List;

/**
 * App推送service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface PushService {

	void handlePushEmail(List<CarAlarmDto> carAlarms, Long userId, Long entId);
}