package com.swd.ljdw.location.entity.dto.business;

import lombok.Data;

/**
 * 行程统计
 * @author Leon 
 * 2018年8月29日 下午9:07:12
 */
@Data
public class DrivingAnalysisVo {
	/** id */
	private Long id;
	/** 设备名称 */
	private String machineName;
	/** imei */
	private String imei;
	/** 行驶时间 */
	private Integer drivingTime;
	/** 里程 */
	private Integer mileage;
	/** 加速次数 */
	private Integer accelerationCount;
	/** 减速次数 */
	private Integer slowdownCount;
	/** 急转弯次数 */
	private Integer sharpturnCount;
	/** 开始时间 */
	private String startTime;
	/** 开始经度 */
	private Double startLon;
	/** 开始纬度 */
	private Double startLat;
	/** 结束时间 */
	private String endTime;
	/** 结束经度 */
	private Double endLon;
	/**结束纬度*/
	private Double endLat;
	/**创建时间*/
	private String createTime;
	/**结束时间*/
	private String updateTime;


}
