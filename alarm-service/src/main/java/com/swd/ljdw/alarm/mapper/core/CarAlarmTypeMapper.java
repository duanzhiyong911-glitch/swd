package com.swd.ljdw.alarm.mapper.core;


import com.swd.ljdw.alarm.entity.po.CarAlarmType;

import java.util.List;

/**
 * 车辆告警类型dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface CarAlarmTypeMapper {
	
	/**
	 * 查询所有
	 * @return
	 */
	List<CarAlarmType> getAll();
	
}