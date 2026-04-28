package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.vo.CarInfoVo;

public interface AlarmDeterminationService {
	void alarmDeterminationProcess(PositionDto position, CarInfoVo carInfoVo);

	void alarmDetermination(PositionDto position);
}
