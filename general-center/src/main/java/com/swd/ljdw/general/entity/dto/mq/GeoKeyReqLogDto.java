package com.swd.ljdw.general.entity.dto.mq;

import lombok.Data;

/**
 * @author xuejun 
 * 2019年4月3日
 */
@Data
public class GeoKeyReqLogDto {
	private Integer geoKeyReqLogId;
	/** geoKeyId */
	private Integer geoKeyId;
	/**名称*/
	private String name;
	/** key */
	private String geoKey;
	/**客户端类型*/
	private Integer clientType;
	/**平台代码*/
	private Integer platformCode;
	/** 周期类型：1按天，2按月  */
	private Integer periodType;
	/** 地址解析平台：1、腾讯；2、谷歌；3、百度；4、其它平台 ；5、PickPoint */
	private Integer addressParsePlatform;
	/** 用户id */
	private Long userId;
	/** 企业id */
	private Long entId;
	/** 用户姓名 */
	private String userName;
	/** 车辆id */
	private Long carId;
	/** 设备名称 */
	private String machineName;
	/** 请求时间 */
	private String requestTime;
	/** 按月分库 */
	private String date;
	private Integer businessType;
	private String lon;
	private String lat;

}
