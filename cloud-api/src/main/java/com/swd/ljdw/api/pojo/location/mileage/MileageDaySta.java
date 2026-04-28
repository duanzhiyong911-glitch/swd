package com.swd.ljdw.api.pojo.location.mileage;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 里程按天分组统计
 * @author Leon 
 * 2017年10月29日 下午2:54:22
 */
@Data
public class MileageDaySta {
	/** 天 */
	@ApiModelProperty(value = "天")
	private String day;
	/** 里程总和 */
	@ApiModelProperty(value = "里程总和(米)")
	private Integer mileage;
	
	/** 车辆id */
	@ApiModelProperty(value = "车辆id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long carId;
	/** 设备名称 */
	@ApiModelProperty(value = "设备名称")
	private String machineName;
	@ApiModelProperty(value = "设备类型")
	private Integer machineType;
	/** 设备imei */
	@ApiModelProperty(value = "设备imei")
	private String imei;
	/** 超速次数 */
	@ApiModelProperty(value = "超速次数")
	private Integer overSpeedCount;
	/** 停车次数 */
	@ApiModelProperty(value = "停车次数")
	private Integer stopCount;
	/** 总油耗  */
	@ApiModelProperty(value = "总油耗")
	private Double fuelConsumptionSum;
	/** 超速阀值  */
	@ApiModelProperty(value = "超速阀值")
	private Double overSpeedValue;

	@ApiModelProperty(value = "用户名")
	private String userName;

	@ApiModelProperty(value = "开始时间")
	private String startTime;

	@ApiModelProperty(value = "结束时间")
	private String endTime;
	
	public MileageDaySta() {
		super();
	}
	
	public MileageDaySta(String day, Integer mileage) {
		super();
		this.day = day;
		this.mileage = mileage;
	}

	public MileageDaySta(String day, String machineName, String imei, Integer mileage,
						 Integer overSpeedCount, Integer stopCount, Double fuelConsumptionSum, Double overSpeedValue) {
		super();
		this.machineName = machineName;
		this.imei = imei;
		this.day = day;
		this.mileage = mileage;
		this.overSpeedCount = overSpeedCount;
		this.stopCount = stopCount;
		this.fuelConsumptionSum = fuelConsumptionSum;
		this.overSpeedValue = overSpeedValue;
	}

	public MileageDaySta(String day, String machineName,Integer machineType, String imei, Integer mileage,
                         Integer overSpeedCount, Integer stopCount, Double fuelConsumptionSum, Double overSpeedValue) {
		super();
		this.machineName = machineName;
		this.machineType = machineType;
		this.imei = imei;
		this.day = day;
		this.mileage = mileage;
		this.overSpeedCount = overSpeedCount;
		this.stopCount = stopCount;
		this.fuelConsumptionSum = fuelConsumptionSum;
		this.overSpeedValue = overSpeedValue;
	}

	public MileageDaySta(String day, Integer mileage, Integer overSpeedCount, Integer stopCount) {
		super();
		this.day = day;
		this.mileage = mileage;
		this.overSpeedCount = overSpeedCount;
		this.stopCount = stopCount;
	}

    public String getDay() {
		return DateUtil.parse(day).toString(DatePattern.NORM_DATE_FORMAT);
	}

	@Override
	public String toString() {
		return "MileageDaySta{" +
				"day='" + day + '\'' +
				", mileage=" + mileage +
				", carId=" + carId +
				", machineName='" + machineName + '\'' +
				", imei='" + imei + '\'' +
				", overSpeedCount=" + overSpeedCount +
				", stopCount=" + stopCount +
				", fuelConsumptionSum=" + fuelConsumptionSum +
				", overSpeedValue=" + overSpeedValue +
				", userName='" + userName + '\'' +
				", startTime='" + startTime + '\'' +
				", endTime='" + endTime + '\'' +
				'}';
	}
}
