package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.CarRemindPushRule;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CarRemindPushRuleDao {
	CarRemindPushRule getByCarId(Long carId);
	
	Integer update(CarRemindPushRule pushRule);
	
	Integer insert(CarRemindPushRule pushRule);
	
}
