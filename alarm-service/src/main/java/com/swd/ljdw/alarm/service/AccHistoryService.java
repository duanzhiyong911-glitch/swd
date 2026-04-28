package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;

public interface AccHistoryService {

	void addHisAcc(PositionDto prePosition, PositionDto position);

}
