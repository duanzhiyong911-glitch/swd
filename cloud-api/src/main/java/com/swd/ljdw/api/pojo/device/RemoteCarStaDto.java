package com.swd.ljdw.api.pojo.device;

import com.swd.ljdw.api.pojo.device.api.CarStatusDto;
import lombok.Data;

import java.util.List;

/**
 * 车辆统计
 * @author Leon 
 * 2017年10月17日 下午1:25:07
 */
@Data
public class RemoteCarStaDto {
	/** 车辆id */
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
	private Integer carGroupId;
	/**状态*/
	private CarStatusDto carStatus;
	/**全部分组*/
	private List<CarGroup> carGroups;


}
