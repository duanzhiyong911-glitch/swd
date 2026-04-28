package com.swd.ljdw.alarm.service;

import cn.hutool.core.lang.Pair;
import com.swd.ljdw.alarm.entity.dto.cache.CarOil;
import com.swd.ljdw.alarm.entity.dto.cache.Terminal;
import com.swd.ljdw.alarm.entity.po.PathPlanAlarmSwitch;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface TerminalCacheService {
	
	Terminal getTypeByImei(String imei);

	Map<String, String> getPreAlarmsTime(String imei);

	void updateAlarmTime(String imei, Map<String, String> alarmMap);

	String getLatestAccTime(String imei);

	Long getCarIdByImei(String imei);
	Map<Integer, CarAlarmSwitch> getCarAlarmSwitch(String imei);

	List<Long> getNodeParentList(String imei);

	CarOil getCarOilByGrade(String imei, Integer grade);

	String getCmdQueueByImei(String imei);

	/**
	 * 断电告警是否已触发
	 * @param imei 设备
	 * @return 断电告警是否已触发
	 */
	boolean isBatteryBreakOccur(String imei);

	/**
	 * 更新断电告警标识
	 * @param imei imei
	 * @param flag 标识
	 */
	void updateBatteryBreakOccur(String imei, String flag);

	/**
	 * 低电告警是否已触发
	 * @param imei 设备
	 * @return 低电告警是否已触发
	 */
	boolean isPowerLackOccur(String imei);

	/**
	 * 更新低电告警标识
	 * @param imei imei
	 * @param flag 标识
	 */
	void updatePowerLackOccur(String imei, String flag);

	/**
	 * 根据carId获取设备对应的路径列表
	 * @param carId carId
	 * @return 路径列表
	 */
	List<PathPlanAlarmSwitch> getPathPlanAlarmSwitchByCarId(Long carId);

	/**
	 * 更新路径规划上次告警时间
	 * @param carId carId
	 * @param switchId 路径规划id
	 * @param lastAlarmTime 告警时间
	 */
	void updatePathPlanAlarmLastTime(Long carId, Long switchId, String lastAlarmTime);

	Integer getOilDetectMethod(String imei);

	Pair<BigDecimal, LocalDateTime> getStealPoint(String imei, Integer fuelTankType);

	void clearStealPoint(String imei, Integer fuelTankType);

	void setStealPoint(String imei, BigDecimal oil, LocalDateTime pointTime, Integer fuelTankType);
	
	String getStealAlarm(String imei, Integer fuelTankType);
	
	void setStealAlarm(String imei, Integer fuelTankType);
	
	void updateLatestAccTime(String imei, String time, String accState);
}
