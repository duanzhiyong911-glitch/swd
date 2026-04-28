package com.swd.ljdw.api.pojo.location.third;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 车辆
 * @author Leon 
 * 2017年8月18日 下午5:48:32
 */
@Data
public class CarDto {
	/** 车辆id */
	@ApiModelProperty(value = "车辆id")
	private Long carId;

	/** 用户id */
	@ApiModelProperty(value = "用户id")
	private Long userId;

	/**代理商名称*/
	@ApiModelProperty(value = "代理商名称")
	private String userName;

	/** 设备型号 */
	@ApiModelProperty(value = "设备型号")
	private Integer machineType;

	/** 设备类型归属 */
	@ApiModelProperty(value = "设备类型归属")
	private Integer machineTypeAscription;

	/** 车辆类型 */
	@ApiModelProperty(value = "车辆类型")
	private Integer carType;

	/** imei */
	@ApiModelProperty(value = "imei")
	private String imei;

	/** 车牌号 */
	private String carNO;

	/** 密码 */
	@ApiModelProperty(value = "密码")
	private String password;

	/** sim卡号 */
	@ApiModelProperty(value = "sim卡号")
	private String simNO;

	/** imsi号 */
	@ApiModelProperty(value = "imsi号")
	private String imsi;

	/** iccid */
	@ApiModelProperty(value = "iccid")
	private String iccid;

	/** 添加时间 */
	@ApiModelProperty(value = "添加时间")
	private String joinTime;

	/** 激活时间 */
	@ApiModelProperty(value = "激活时间")
	private String activeTime;

	/** 更新时间 */
	@ApiModelProperty(value = "更新时间")
	private String updateTime;

	/** 服务时间 */
	@ApiModelProperty(value = "服务时间")
	private String serviceTime;

	@ApiModelProperty(value = "serviceTimeOrigin")
	private String serviceTimeOrigin;

	/** 平台时间 */
	@ApiModelProperty(value = "平台时间")
	private String platformTime;

	/** 销售时间 */
	@ApiModelProperty(value = "销售时间")
	private String saleTime;

	/** 服务状态 */
	@ApiModelProperty(value = "服务状态")
	private Integer serviceState;

	/** 车主手机 */
	@ApiModelProperty(value = "车主手机")
	private String driverTel;

	/** 车主姓名 */
	@ApiModelProperty(value = "车主姓名")
	private String driverName;

	/** 邮箱 */
	@ApiModelProperty(value = "邮箱")
	private String email;

	/** 地址 */
	@ApiModelProperty(value = "地址")
	private String address;

	/** 短号 */
	@ApiModelProperty(value = "短号")
	private String shortPhone;

	/** 设备名称 */
	@ApiModelProperty(value = "设备名称")
	private String machineName;

	/** 备注 */
	@ApiModelProperty(value = "备注")
	private String remark;

	/** 经销商备注 */
	@ApiModelProperty(value = "经销商备注")
	private String agentRemark;

	/**超速告警开关*/
	@ApiModelProperty(value = "超速告警开关")
	private Boolean overSpeedSwitch;

	/**超速告警值*/
	@ApiModelProperty(value = "超速告警值")
	private Double overSpeedValue;

	/**是否是无线*/
	@ApiModelProperty(value = "是否是无线")
	private Boolean wireless;

	/**所属分组id*/
	@ApiModelProperty(value = "所属分组id")
	private Integer carGroupId;

	/**所属分组name*/
	@ApiModelProperty(value = "所属分组name")
	private String name;

//	/**车辆状态*/
//	@ApiModelProperty(value = "车辆状态")
//	private CarStatusDto carStatus;

	/**百公里油耗*/
	@ApiModelProperty(value = "百公里油耗")
	private Double fuelConsumption;

	/**是否可imei登录*/
	@ApiModelProperty(value = "是否可imei登录")
	private Boolean imeiLoginFlag;

//	/**所属组id组名*/
//	@ApiModelProperty(value = "所属组id组名")
//	private List<CarGroup> carGroups;
//	@ApiModelProperty(value = "车辆警报开关")
//	private List<CarAlarmSwitchDto> carAlarmSwitches;
	/**用户类型*/
	@ApiModelProperty(value = "用户类型")
	private Integer userType;
	/** 设备类型 0:其他类型设备 1：视频设备*/
	@ApiModelProperty(value = "设备类型 0:其他类型设备 1：视频设备")
	private Integer deviceType;
	/** C端服务状态 */
	@ApiModelProperty(value = "C端服务状态")
	private Integer serviceType;
	/** C端服务状态：0.无 1.服务激活 2.服务未激活 */
	private Integer clientServiceStatus;
	@ApiModelProperty(value = "车辆用户的token")
	private String token;

	/** 企业id */
	private Long entId;
	/** 部门id */
	private Long deptId;

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((carId == null) ? 0 : carId.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		CarDto other = (CarDto) obj;
		if (carId == null) {
			if (other.carId != null)
				return false;
		} else if (!carId.equals(other.carId))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "CarDto{" +
				"carId=" + carId +
				", userId=" + userId +
				", userName='" + userName + '\'' +
				", machineType=" + machineType +
				", carType=" + carType +
				", imei='" + imei + '\'' +
				", carNO='" + carNO + '\'' +
				", password='" + password + '\'' +
				", simNO='" + simNO + '\'' +
				", imsi='" + imsi + '\'' +
				", iccid='" + iccid + '\'' +
				", joinTime='" + joinTime + '\'' +
				", activeTime='" + activeTime + '\'' +
				", updateTime='" + updateTime + '\'' +
				", serviceTime='" + serviceTime + '\'' +
				", serviceTimeOrigin='" + serviceTimeOrigin + '\'' +
				", platformTime='" + platformTime + '\'' +
				", saleTime='" + saleTime + '\'' +
				", serviceState=" + serviceState +
				", driverTel='" + driverTel + '\'' +
				", driverName='" + driverName + '\'' +
				", email='" + email + '\'' +
				", address='" + address + '\'' +
				", shortPhone='" + shortPhone + '\'' +
				", machineName='" + machineName + '\'' +
				", remark='" + remark + '\'' +
				", agentRemark='" + agentRemark + '\'' +
				", overSpeedSwitch=" + overSpeedSwitch +
				", overSpeedValue=" + overSpeedValue +
				", wireless=" + wireless +
				", carGroupId=" + carGroupId +
				", name='" + name + '\'' +
//				", carStatus=" + carStatus +
				", fuelConsumption=" + fuelConsumption +
				", imeiLoginFlag=" + imeiLoginFlag +
//				", carGroups=" + carGroups +
//				", carAlarmSwitches=" + carAlarmSwitches +
				", userType=" + userType +
				", deviceType=" + deviceType +
				", serviceType=" + serviceType +
				'}';
	}
}
