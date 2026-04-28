package com.swd.ljdw.api.pojo.location.mileage;

import lombok.Data;

/**
 * 行程统计
 * @author Leon 
 * 2018年8月29日 下午9:07:12
 */
@Data
public class DistanceStaResDto {
	/** 车辆id */
	private Long carId;
	/** 开始时间 */
	private String startTime;
	/** 结束时间 */
	private String endTime;
	/** 里程 */
	private Integer mileage;
	/** 开始经度 */
	private Double startLon;
	/** 开始纬度 */
	private Double startLat;
	/** 结束经度 */
	private Double endLon;
	/** 结束纬度 */
	private Double endLat;
	/** 开始经度 */
	private Double startLonC;
	/** 开始纬度 */
	private Double startLatC;
	/** 结束经度 */
	private Double endLonC;
	/** 结束纬度 */
	private Double endLatC;
	/**开始主油量*/
	private Integer startOil;
	/**结束主油量*/
	private Integer endOil;
	/**开始副油量*/
	private Integer startOil1;
	/**结束副油量*/
	private Integer endOil1;
	/**百公里油耗*/
	private Integer fuelConsumption;
	private String tempTime;

	private Integer averageSpeed;
	private Integer maxSpeed;

	//给pc端使用的字段
	private Integer averageSpeedPc;
	private Integer maxSpeedPc;

	private String machineName;
	private String drivingTime;
	// 急加速
	private Integer accelerationCount;
	// 急减速
	private Integer slowdownCount;
	// 急转弯
	private Integer sharpturnCount;
	private String imei;
	private String custormName;

}
