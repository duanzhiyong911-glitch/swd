package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 车辆
 * @author Leon 
 * 2017年8月18日 下午5:48:32
 */
@Data
public class CarAddReqDto {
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
	 * 设备型号
	 */
	@ApiModelProperty(value = "设备型号")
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
	 * 设备名称
	 */
	@ApiModelProperty(value = "设备名称")
	private String machineName;

	/**
	 * 车牌号
	 */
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
	 * 服务状态
	 */
	@ApiModelProperty(value = "服务状态")
	private Integer serviceState;

	/**
	 * 服务时间
	 */
	@ApiModelProperty(value = "服务时间")
	private String serviceTime;

	/**
	 * 平台时间
	 */
	@ApiModelProperty(value = "平台时间")
	private String platformTime;

	/**
	 * 销售时间
	 */
	@ApiModelProperty(value = "销售时间")
	private String saleTime;

	/**
	 * 车主手机
	 */
	@ApiModelProperty(value = "车主手机")
	private String driverTel;

	/**
	 * 车主姓名
	 */
	@ApiModelProperty(value = "车主姓名")
	private String driverName;

	/**
	 * 邮箱
	 */
	@ApiModelProperty(value = "邮箱")
	private String email;

	/**
	 * 地址
	 */
	@ApiModelProperty(value = "地址")
	private String address;

	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	/**
	 * 短号
	 */
	@ApiModelProperty(value = "短号")
	private String shortPhone;

	/**
	 * 所属分组id
	 */
	@ApiModelProperty(value = "所属分组id")
	private Integer carGroupId;

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((carId == null) ? 0 : carId.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		CarAddReqDto other = (CarAddReqDto) obj;
		if (carId == null) {
			return other.carId == null;
		} else {
			return carId.equals(other.carId);
		}
	}
}
