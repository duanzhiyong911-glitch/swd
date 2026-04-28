package com.swd.ljdw.api.pojo.location.mileage;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 运行统计总览
 * @author Leon 
 * 2017年10月29日 下午4:15:11
 */
@Data
public class StatusStaOverview {
	/** 车辆id */
	@ApiModelProperty(value = "车辆id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long carId;
	/** 设备名称 */
	@ApiModelProperty(value = "设备名称")
	private String machineName;
	/** 里程（m） */
	@ApiModelProperty(value = "里程（m）")
	private Integer mileage;
	/** 里程（km） */
	@ApiModelProperty(value = "里程（km）")
	private Integer kilometre;
	/** 停车次数 */
	@ApiModelProperty(value = "停车次数")
	private Integer stopCount;
	/** 超速次数 */
	@ApiModelProperty(value = "超速次数")
	private Integer overSpeedCount;
	/** 总油耗  */
	@ApiModelProperty(value = "总油耗")
	private Double fuelConsumptionSum;

	/**
	 * 设备所属账号
	 */
	@ApiModelProperty(value = "设备所属账号")
	private String belongAccountName;
	
	public StatusStaOverview() {
		super();
	}
	
	public StatusStaOverview(Long carId, String machineName, Integer mileage, Integer stopCount, Integer overSpeedCount) {
		super();
		this.carId = carId;
		this.machineName = machineName;
		this.mileage = mileage;
		this.stopCount = stopCount;
		this.overSpeedCount = overSpeedCount;
	}
	
	public StatusStaOverview(Long carId, String machineName, Integer mileage, Integer stopCount, Integer overSpeedCount, Double fuelConsumptionSum) {
		super();
		this.carId = carId;
		this.machineName = machineName;
		this.mileage = mileage;
		this.stopCount = stopCount;
		this.overSpeedCount = overSpeedCount;
		this.fuelConsumptionSum = fuelConsumptionSum;
	}

	public StatusStaOverview(Long carId, String machineName, Integer mileage, Integer stopCount, Integer overSpeedCount, Double fuelConsumptionSum, String belongAccountName) {
		super();
		this.carId = carId;
		this.machineName = machineName;
		this.mileage = mileage;
		this.stopCount = stopCount;
		this.overSpeedCount = overSpeedCount;
		this.fuelConsumptionSum = fuelConsumptionSum;
		this.belongAccountName = belongAccountName;
	}

	@Override
	public String toString() {
		return "StatusStaOverview [carId=" + carId + ", machineName=" + machineName + ", mileage=" + mileage
				+ ", stopCount=" + stopCount + ", overSpeedCount=" + overSpeedCount + ", fuelConsumptionSum="
				+ fuelConsumptionSum + ", belongAccountName=" + belongAccountName
				+ "]";
	}

}
