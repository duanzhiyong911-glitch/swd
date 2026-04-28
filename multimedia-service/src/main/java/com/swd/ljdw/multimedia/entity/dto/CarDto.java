package com.swd.ljdw.multimedia.entity.dto;

import com.alibaba.fastjson.annotation.JSONField;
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
	/** 密码 */
	@JSONField(serialize = false)
	private String password;
	/** sim卡号 */
	private String simNO;
	/** imsi号 */
	private String imsi;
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
	
	private String serviceTimeOrigin;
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
	/** 邮箱 */
	private String email;
	/** 地址 */
	private String address;
	/** 短号 */
	private String shortPhone;
	/** 设备名称 */
	private String machineName;
	/** 备注 */
	private String remark;
	/** 经销商备注 */
	private String agentRemark;
	/**超速告警开关*/
	private Boolean overSpeedSwitch;
	/**超速告警值*/
	private Double overSpeedValue;
	/**是否是无线*/
	private Boolean wireless;
	/**所属分组id*/
	private Integer carGroupId;
	/**所属分组name*/
	private String name;
	/**百公里油耗*/
	private Double fuelConsumption;
	/**是否可imei登录*/
	private Boolean imeiLoginFlag;
	/**用户类型*/
	private Integer userType;
	/**C端服务状态：0.无 1.服务激活 2.服务未激活*/
	private Integer clientServiceStatus;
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


}
