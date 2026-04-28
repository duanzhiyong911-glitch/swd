package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.po.CarRemindMsg;
import com.swd.ljdw.device.entity.po.CarRemindPushRule;

import java.util.List;

public interface CarRemindPushRuleService {
	
	CarRemindPushRule getByCarId(Long carId);
	
	void update(CarRemindPushRule pushRule);
	
	void insert(CarRemindPushRule pushRule);

	void edit(CarRemindPushRule pushRule);

    void handlePushRemindEmail(List<CarRemindMsg> remindMsgs);
}
