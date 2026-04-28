package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;

/**
 * 车辆告警处理service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarAlarmHandleService {  
	
	/**
	 * 告警处理
	 */
	void handleAlarm(PositionDto position);

	/**
	 * 上下班打卡告警处理
	 * @param punchRecord
	 */
	void punchHandleAlarm(RemotePunchRecordDto punchRecord);

}  