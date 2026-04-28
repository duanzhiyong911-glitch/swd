package com.swd.ljdw.api.pojo.device;

import lombok.Data;

/**
 * Acc历史
 * @author Leon 
 * 2018年7月30日 下午8:36:22
 */
@Data
public class AccHistoryDto {
	private String machineName;
	/** imei */
	private String imei;
	/** 定位时间 */
	private String pointDt;
	/** ACC状态 */
	private Integer state;
	/** 停留时间 */
	private Integer time;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;
	/** 备注 */
	private String remark;
	/**校验的经度*/
	private Double lonc;
	/**校验的纬度*/
	private Double latc;
	/**ACC 指定状态的开始时间*/
	private String startTime;
	/**ACC 指定状态的结束时间*/
	private String endTime;
}
