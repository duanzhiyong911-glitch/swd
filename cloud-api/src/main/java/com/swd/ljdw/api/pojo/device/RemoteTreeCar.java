package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 车辆树结构
 * @author Leon 
 * 2017年9月12日 下午3:37:04
 */
@Data
public class RemoteTreeCar implements Comparable<RemoteTreeCar>{
	/** 车辆id */
	@ApiModelProperty("车辆id")
	private Long carId;
	/** 车辆imei */
	@ApiModelProperty("车辆imei")
	private String imei;
	/** 用户id */
	@ApiModelProperty("用户id")
	private Long userId;
	/** 车辆分组id */
	@ApiModelProperty("车辆分组id")
	private Long carGroupId;
	/** 车牌号 */
	@ApiModelProperty("车牌号")
	private String carNO;
	/** 设备名称 */
	@ApiModelProperty("设备名称")
	private String machineName;
	/** 设备类型 */
	@ApiModelProperty("设备类型")
	private Integer machineType;
	/** 车辆类型 */
	@ApiModelProperty("车辆类型")
	private Integer carType;
	/** 激活时间 */
	@ApiModelProperty("激活时间")
	private String activeTime;
	/** 服务时间 */
	@ApiModelProperty("服务时间")
	private String serviceTime;
	@ApiModelProperty("用户到期时间")
	private String customExpireTime;
	/** 平台到期时间 */
	@ApiModelProperty("平台到期时间")
	private String platformTime;
	/** 车辆状态 */
	@ApiModelProperty("车辆状态")
	private String serviceState;
	/**是否是无线*/
	@ApiModelProperty("是否是无线")
	private Boolean wireless;
	/**车辆状态*/
	@ApiModelProperty("车辆状态")
	private CarStatusDto carStatus;
	/**是否绑定电子围栏*/
	@ApiModelProperty("是否绑定电子围栏")
	private Boolean boundFence;
	/**
	 * 是否激活
	 */
	@ApiModelProperty("是否激活")
	private Integer status;

	/**
	 * 设备类型 ，1普通设备，2视频设备
	 */
	@ApiModelProperty("设备类型 ，1普通设备，2视频设备")
	private Integer deviceType;

	@ApiModelProperty("企业id")
	private Long entId;

	@ApiModelProperty("部门id")
	private Long deptId;

	@ApiModelProperty("设备类型归属")
	private Integer machineTypeAscription;

	@Override
	public String toString() {
		return "TreeCar [carId=" + carId + ", imei=" + imei + ", userId=" + userId + ", carGroupId=" + carGroupId
				+ ", carNO=" + carNO + ", machineName=" + machineName + ", machineType=" + machineType + ", carType="
				+ carType + ", activeTime=" + activeTime + ", serviceTime=" + serviceTime + ", platformTime="
				+ platformTime + ", serviceState=" + serviceState + ", wireless=" + wireless
				+ ", carStatus=" + carStatus + ", boundFence=" + boundFence + ", entId=" + entId + ", deptId=" + deptId + ", machineTypeAscription=" + machineTypeAscription + "]";
	}

	@Override
	public int compareTo(RemoteTreeCar tc) {
		if(this.getCarStatus()!=null&&tc.getCarStatus()!=null){
			if(this.getCarStatus().getOnline()==1&&tc.getCarStatus().getOnline()==1){
				return this.getCarStatus().getSpeed().compareTo(tc.getCarStatus().getSpeed());
			}else{
				return this.getCarStatus().getOnline().compareTo(tc.getCarStatus().getOnline());
			}
		}else if(this.getCarStatus()!=null&&tc.getCarStatus()==null){
			return 1;
		}else if(this.getCarStatus()==null&&tc.getCarStatus()==null){
			return 0;
		}
		
		return -1;
	}

}
