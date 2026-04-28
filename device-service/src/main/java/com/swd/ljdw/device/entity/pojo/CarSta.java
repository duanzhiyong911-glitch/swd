package com.swd.ljdw.device.entity.pojo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 车辆统计
 * @author Leon 
 * 2017年10月17日 下午1:25:07
 */
@Data
@ToString
public class CarSta {
	/** 车辆id */
	@JsonSerialize(using = ToStringSerializer.class)
	private Long carId;
	/** 车牌号 */
	private String carNO;
	/** IMEI */
	private String imei;
	/** 用户id */
	private Long userId;
	/** 设备名称 */
	private String machineName;
	/** 代理商名称 */
	private String userName;
	/** sim卡号 */
	private String simNO;
	/** 设备类型 */
	private Integer machineType;
	/** 设备类型名称 */
	private String machineTypeName;
	/** 激活时间 */
	private String joinTime;
	/** 平台时间 */
	private String platformTime;
	/** 用户时间 */
	private String serviceTime;
	/** 服务状态 */
	private Integer serviceState;
	/** 时间 */
	private String dataDt;
	/**组名*/
	private String name;
	/**组ID*/
	private Long carGroupId;
	/**状态*/
	private CarStatusDto carStatus;
	/**全部分组*/
	private List<CarGroupDto> carGroups;
	/** 组织id */
	private Long entId;

	/** 组织名称 */
	private String entName;

	/** 定位时间 */
	private String pointDt;

	/** 经纬度 */
	private String lon;

	private String lat;


}
