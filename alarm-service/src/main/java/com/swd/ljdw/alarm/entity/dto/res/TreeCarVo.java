package com.swd.ljdw.alarm.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 车辆树结构
 * @author Leon 
 * 2017年9月12日 下午3:37:04
 */
@Data
public class TreeCarVo{
	/** 车辆id */
	@ApiModelProperty(value = "车辆id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long carId;
	/** 车辆imei */
	@ApiModelProperty(value = "车辆imei")
	private String imei;
	/** 用户id */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/** 车辆分组id */
	@ApiModelProperty(value = "车辆分组id")
	private Integer carGroupId;
	/** 车牌号 */
	@ApiModelProperty(value = "车牌号")
	private String carNO;
	/** 设备名称 */
	@ApiModelProperty(value = "设备名称")
	private String machineName;
	/** 设备类型 */
	@ApiModelProperty(value = "设备类型")
	private Integer machineType;
	/** 车辆类型 */
	@ApiModelProperty(value = "车辆类型")
	private Integer carType;
	/** 激活时间 */
	@ApiModelProperty(value = "激活时间")
	private String activeTime;
	/** 服务时间 */
	@ApiModelProperty(value = "服务时间")
	private String serviceTime;
	/** 平台到期时间 */
	@ApiModelProperty(value = "平台到期时间")
	private String platformTime;
	/** 车辆状态 */
	@ApiModelProperty(value = "车辆状态")
	private String serviceState;
	/**是否是无线*/
	@ApiModelProperty(value = "是否是无线")
	private Boolean wireless;
	/**是否关注*/
	@ApiModelProperty(value = "是否关注")
	private Boolean focus;
	/**车辆状态*/
	@ApiModelProperty(value = "车辆状态")
	private CarStatusVo carStatus;
	/**是否绑定电子围栏*/
	@ApiModelProperty(value = "是否绑定电子围栏")
	private Boolean boundFence;
	@ApiModelProperty(value = "是否激活")
	private Integer status;
	@ApiModelProperty(value = "设备类型 ，1普通设备，2视频设备")
	private Integer deviceType;
	@ApiModelProperty(value = "所属客户名称")
	private String customName;
	@ApiModelProperty(value = "设备类型名称")
	private String machineTypeName;

}
