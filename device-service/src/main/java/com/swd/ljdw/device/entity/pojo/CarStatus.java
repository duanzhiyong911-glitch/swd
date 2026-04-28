package com.swd.ljdw.device.entity.pojo;

import com.swd.ljdw.api.pojo.device.CarStatusLocationInfo;
import com.swd.ljdw.device.entity.pojo.vo.pathplan.CarPathPlanAlarmPopUpVo;
import lombok.Data;

import java.util.List;

/**
 * 车辆状态
 * @author Leon 
 * 2017年9月12日 下午4:28:58
 */
@Data
public class CarStatus  extends CarStatusLocationInfo {
	/** 车辆id */
	private Long carId;
	/** imei号 */
	private String imei;
	/** 激活时间 */
	private String activeTime;
	/** 是否在线 */
	private Integer online;
	/** 定位时间 */
	private Long pointTime;
	/** 心跳时间 */
	private Long heartTime;
	/** 静止时间 */
	private Long staticTime;
	/** 定位类型 */
	private Integer pointType;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;
	/** 经度 */
	private Double lonc;
	/** 纬度 */
	private Double latc;
	/** 速度 */
	private Integer speed;
	/**
	 * 运动状态
	 */
	private Integer run;
	/** 方向 */
	private Integer dir;
	/** 状态 */
	private String status;
	/** 告警 */
	private String alarm;
	/** 扩展数据 */
	private String exData;
	/** 备注 */
	private String remark;
	/**网关类型*/
	private String gateType;
	/**至0前的速度*/
	private Integer orginalSpeed;
	/** 定位方式描述 */
	private String pointTypeDes;
	/** 设备类型 */
	private Integer machineType;
	/**acc状态 0：关, 1：开, -1:无*/
	private Integer accStatus;

	/**acc时间*/
	private long accTime;

	/**
	 * 路径告警
	 * */
	private List<CarPathPlanAlarmPopUpVo> carPathPlanAlarmPopUpVos;

	/**
	 * S711L型号定位包特殊字段
	 * 总里程（车机里程，车速里程，GPS里程）
	 * 单位：km
	 */
	private Double totalMileage;

	/**
	 * S711L定位包特殊字段
	 * 总里程类型（1.车机里程 2.车速里程 3.GPS里程）
	 */
	private Integer totalMileageType;

	/**
	 * S711L定位包特殊字段
	 * vin码
	 */
	private String vin;

	/**
	 * 步数(手机定位字段)
	 */
	private Integer stepNumber;
	/**
	 * 场景(手机定位字段)1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线
	 */
	private Integer sceneType;
	/**
	 * 是否是无线：1.是 0.否
	 */
	private Boolean wireless;
	/**
	 * 远程开关机状态：1.在线 0.离线
	 */
	private Integer remoteOfflineState;
	/**
	 * 设防状态：0.撤防 1.设防
	 */
	private String defenceStatus;
}
