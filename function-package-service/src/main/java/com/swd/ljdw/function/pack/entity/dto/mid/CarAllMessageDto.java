/**
 * 
 */
package com.swd.ljdw.function.pack.entity.dto.mid;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *  @author gsb
 *
 * @date 2020年6月2日  
 */
@Data
public class CarAllMessageDto {

	/**
	 * 车辆id
	 */
	@ApiModelProperty(value = "车辆id")
	private Long carId;

	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;

	/**
	 * 代理商名称
	 */
	@ApiModelProperty(value = "代理商名称")
	private String userName;

	/**
	 * 设备类型
	 */
	@ApiModelProperty(value = "设备类型")
	private Integer machineType;

	/**
	 * 车辆类型
	 */
	@ApiModelProperty(value = "车辆类型")
	private Integer carType;

	/**
	 * imei
	 */
	@ApiModelProperty(value = "imei")
	private String imei;

	/**
	 * 车牌号
	 */
	@ApiModelProperty(value = "车牌号")
	private String carNO;

	/**
	 * 密码
	 */
	@ApiModelProperty(value = "密码")
	private String password;

	/**
	 * sim卡号
	 */
	@ApiModelProperty(value = "sim卡号")
	private String simNO;

	/**
	 * imsi号
	 */
	@ApiModelProperty(value = "imsi号")
	private String imsi;

	/**
	 * iccid
	 */
	@ApiModelProperty(value = "iccid")
	private String iccid;

	/**
	 * 添加时间
	 */
	@ApiModelProperty(value = "添加时间")
	private String joinTime;

	/**
	 * 激活时间
	 */
	@ApiModelProperty(value = "激活时间")
	private String activeTime;

	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private String updateTime;

	/**
	 * 服务时间
	 */
	@ApiModelProperty(value = "服务时间")
	private String serviceTime;


	@ApiModelProperty(value = "服务起始时间")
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
	/** 是否在线 */
	@ApiModelProperty(value = "是否在线")
	private Integer online;
	/** 定位时间 */
	@ApiModelProperty(value = "定位时间")
	private Long pointTime;
	/** 心跳时间 */
	@ApiModelProperty(value = "心跳时间")
	private Long heartTime;
	/** 静止时间 */
	@ApiModelProperty(value = "静止时间")
	private Long staticTime;
	/** 定位类型 */
	@ApiModelProperty(value = "定位类型")
	private Integer pointType;
	/** 经度 */
	@ApiModelProperty(value = "经度")
	private Double lon;
	/** 纬度 */
	@ApiModelProperty(value = "纬度")
	private Double lat;
	/** 经度 */
	@ApiModelProperty(value = "经度")
	private Double lonc;
	/** 纬度 */
	@ApiModelProperty(value = "纬度")
	private Double latc;
	/** 速度 */
	@ApiModelProperty(value = "速度")
	private Integer speed;
	/** 方向 */
	@ApiModelProperty(value = "方向")
	private Integer dir;
	/** 状态 */
	@ApiModelProperty(value = "状态")
	private String status;
	/** 告警 */
	@ApiModelProperty(value = "告警")
	private String alarm;
	/** 扩展数据 */
	@ApiModelProperty(value = "扩展数据")
	private String exData;
	/**网关类型*/
	@ApiModelProperty(value = "网关类型")
	private String gateType;
	/**至0前的速度*/
	@ApiModelProperty(value = "至0前的速度")
	private Integer orginalSpeed;
	/**车辆状态*/
	@ApiModelProperty(value = "车辆状态")
	private CarStatusDto carStatus;


	@Override
	public String toString() {
		return "CarAllMessage [carId=" + carId + ", userId=" + userId + ", userName=" + userName + ", machineType="
				+ machineType + ", carType=" + carType + ", imei=" + imei + ", carNO=" + carNO + ", password="
				+ password + ", simNO=" + simNO + ", imsi=" + imsi + ", iccid=" + iccid + ", joinTime=" + joinTime
				+ ", activeTime=" + activeTime + ", updateTime=" + updateTime + ", serviceTime=" + serviceTime
				+ ", serviceTimeOrigin=" + serviceTimeOrigin + ", platformTime=" + platformTime + ", saleTime="
				+ saleTime + ", serviceState=" + serviceState + ", driverTel=" + driverTel + ", driverName="
				+ driverName + ", email=" + email + ", address=" + address + ", shortPhone=" + shortPhone
				+ ", machineName=" + machineName + ", remark=" + remark + ", overSpeedSwitch=" + overSpeedSwitch
				+ ", overSpeedValue=" + overSpeedValue + ", wireless=" + wireless + ", carGroupId=" + carGroupId
				+ ", name=" + name + ", online=" + online + ", pointTime=" + pointTime + ", heartTime=" + heartTime
				+ ", staticTime=" + staticTime + ", pointType=" + pointType + ", lon=" + lon + ", lat=" + lat
				+ ", lonc=" + lonc + ", latc=" + latc + ", speed=" + speed + ", dir=" + dir + ", status=" + status
				+ ", alarm=" + alarm + ", exData=" + exData + ", gateType=" + gateType + ", orginalSpeed="
				+ orginalSpeed + "]";
	}
	
	
}
