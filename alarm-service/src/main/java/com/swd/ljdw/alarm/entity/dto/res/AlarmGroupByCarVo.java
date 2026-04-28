package com.swd.ljdw.alarm.entity.dto.res;

import com.swd.ljdw.api.pojo.alarm.AlarmCountVo;

import java.util.List;

/**
 * 车辆告警总计
 * @author Leon 
 * 2017年10月28日 下午4:57:40
 */
public class AlarmGroupByCarVo {
	/** 车辆id */
	private Long carId;
	/** 设备名称 */
	private String machineName;
	/** 告警分类统计 */
	private List<AlarmCountVo> alarmCounts;


	public AlarmGroupByCarVo() {
		super();
	}

	public AlarmGroupByCarVo(Long carId, String machineName, List<AlarmCountVo> alarmCounts) {
		super();
		this.carId = carId;
		this.machineName = machineName;
		this.alarmCounts = alarmCounts;
	}

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}
	
	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	public List<AlarmCountVo> getAlarmCounts() {
		return alarmCounts;
	}

	public void setAlarmCounts(List<AlarmCountVo> alarmCounts) {
		this.alarmCounts = alarmCounts;
	}

	@Override
	public String toString() {
		return "AlarmGroupByCar [carId=" + carId + ", machineName=" + machineName + ", alarmCounts=" + alarmCounts + "]";
	}

}
