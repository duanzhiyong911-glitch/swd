package com.swd.ljdw.device.entity.pojo.carTask;

import com.swd.ljdw.api.pojo.alarm.AlarmDrivingStaVo;
import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverview;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.api.pojo.device.OilStaBo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 车辆
 * @author Leon 
 * 2017年8月18日 下午5:48:32
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarTaskDto {
	/** 车辆id */
	private Long carId;
	/** 用户id */
	private Long userId;

	/**所属账号*/
	private String userName;
	/** 设备备注 */
	private String carRemark;

	/** 设备类型 */
	private Integer machineType;

	/** 设备类型名称 */
	private String machineTypeName;

	/** imei */
	private String imei;
	/** 车牌号 */
	private String carNO;

	/** sim卡号 */
	private String simNO;

	/** imsi号 */
	private String imsi;

	/** iccid */
	private String iccid;

	/***
	 * <pre>
	 *  0: 正常
	 *  1: 空号
	 *  2: 到期停机
	 *  3: 超额停机停网络GPRS
	 *  4: 未开套餐
	 *  5: 待开机
	 *  6: 待开gprs
	 * </pre>
	 *
	 */
	private Integer iccidState;

	/**iccid状态名称*/
	private String iccidStateName;

	/** 添加时间 */
	private String joinTime;

	/** 激活时间 */
	private String activeTime;

	/** 服务时间 */
	private String serviceTime;
	/** 平台时间 */
	private String platformTime;
	/** 销售时间 */
	private String saleTime;

	/** 服务状态 */
	private Integer serviceState;

	/** 设备名称 */
	private String machineName;

	/**所属分组id*/
	private Long carGroupId;
	/**所属分组name*/
	private String groupName;


	/**车辆状态*/
	private CarStatusDto carStatus;

	private IotCardsVo iotCardsVo;

	// 运行总览
	private StatusStaOverview statusStaOverview;

	// 油量统计
	private OilStaBo oilStaBo;

	// 驾驶行为
	private AlarmDrivingStaVo drivingSta;


	/**联系人电话*/
	private String driverTel;

	/** 企业id */
	private Long entId;

	/** 所属客户 */
	private String entName;

}
