package com.swd.ljdw.alarm.service;
  
import com.swd.ljdw.alarm.entity.po.CarAlarmType;

import java.util.List;

/**
 * 车辆告警类型service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarAlarmTypeService {  
	
	/**
	 * 查询所有
	 * @return
	 */
	List<CarAlarmType> getAll();

	/**
	 * 告警类型翻译
	 * */
	String transAlarmType(Integer alarmType, String lang);

	/**
	 * 告警类型翻译
	 * */
	String transAlarmType(String alarmTypeStr, String lang);
	
}  