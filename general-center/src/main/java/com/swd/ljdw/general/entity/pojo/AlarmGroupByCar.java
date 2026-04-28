package com.swd.ljdw.general.entity.pojo;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 车辆告警总计
 *
 * @author Leon
 * 2017年10月28日 下午4:57:40
 */
@Schema (name = "AlarmGroupByCar", description = "车辆告警总计")
public class AlarmGroupByCar {

	/**
	 * 车辆id
	 */
	@Schema (description = "车辆id", example = "1", type = "Long", required = true)
	private Long carId;

	/**
	 * 设备名称
	 */
	@Schema (description = "设备名称", example = "1", type = "String", required = true)
	private String machineName;

	/**
	 * 告警分类统计
	 */
	@ArraySchema (schema = @Schema (description = "告警分类统计", implementation = AlarmCount.class))
	private List<AlarmCount> alarmCounts;


	public AlarmGroupByCar () {

		super();
	}

	public AlarmGroupByCar (Long carId, String machineName, List<AlarmCount> alarmCounts) {

		super();
		this.carId       = carId;
		this.machineName = machineName;
		this.alarmCounts = alarmCounts;
	}

	public Long getCarId () {

		return carId;
	}

	public void setCarId (Long carId) {

		this.carId = carId;
	}

	public String getMachineName () {

		return machineName;
	}

	public void setMachineName (String machineName) {

		this.machineName = machineName;
	}

	public List<AlarmCount> getAlarmCounts () {

		return alarmCounts;
	}

	public void setAlarmCounts (List<AlarmCount> alarmCounts) {

		this.alarmCounts = alarmCounts;
	}

	@Override
	public String toString () {

		return "AlarmGroupByCar [carId=" + carId + ", machineName=" + machineName + ", alarmCounts=" + alarmCounts + "]";
	}

}
