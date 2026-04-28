package com.swd.ljdw.api.pojo.device.api;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 *  @author gsb
 *
 * @date 2020年1月8日  
 */
@Data
@ToString
public class CarAllStatus {
	
	/** 车辆id */
	private Long carId;
	/** 用户id */
	private Long userId;
	/**代理商名称*/
	private String userName;
	/** 设备类型 */
	private Integer machineType;
	/** 车辆类型 */
	private Integer carType;
	/** imei */
	private String imei;
	/** 车牌号 */
	private String carNO;
	/** sim卡号 */
	private String simNO;
	/** iccid */
	private String iccid;
	/** 添加时间 */
	private String joinTime;
	/** 激活时间 */
	private String activeTime;
	/** 更新时间 */
	private String updateTime;
	/** 服务时间 */
	private String serviceTime;
	/** 平台时间 */
	private String platformTime;
	/** 销售时间 */
	private String saleTime;
	/** 服务状态 */
	private Integer serviceState;
	/** 车主手机 */
	private String driverTel;
	/** 车主姓名 */
	private String driverName;
	/** 设备名称 */
	private String machineName;
	/** 备注 */
	private String remark;
	/**是否是无线*/
	private Boolean wireless;
	/**所属分组id*/
	private Long carGroupId;
	/**扩展数据*/
	private String exData;
	/**今日里程*/
	private long dayMileage;
	/**三天油耗*/
	private Integer threeDayOilVol;
	/**超速告警值*/
	private Double overSpeedValue;
	/**所属分组*/
	private List<CarGroupDto> carGroups;
	/**车辆状态*/
	private CarStatusDto carStatus;

	private String groupName;
	/**设置的百公里油耗*/
	private String fuelConSumption;

	private Integer serviceType;
	@ApiModelProperty("（C端专用字段）服务状态：1.服务激活 2.服务未激活")
	private Integer clientServiceStatus;


	private Integer packVersion;
	/** 设备类型归属 */
	@ApiModelProperty(value = "设备类型归属：1.宠物 2.车")
	private Integer machineTypeAscription;
}
