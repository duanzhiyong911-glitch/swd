package com.swd.ljdw.device.entity.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.api.pojo.device.CarStatusLocationInfo;
import com.swd.ljdw.device.entity.pojo.vo.pathplan.CarPathPlanAlarmPopUpVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 车辆状态
 * @author Leon 
 * 2017年9月12日 下午4:28:58
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CarStatusDto  extends CarStatusLocationInfo {
	/** 车辆id */
	@ApiModelProperty("设备id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long carId;
	@ApiModelProperty("imei")
	private String imei;
	@ApiModelProperty("激活时间")
	private String activeTime;
	@ApiModelProperty("是否在线")
	private Integer online;
	@ApiModelProperty("pointTime")
	private Long pointTime;
	@ApiModelProperty("心跳时间")
	private Long heartTime;
	@ApiModelProperty("静止时间")
	private Long staticTime;
	@ApiModelProperty("定位类型")
	private Integer pointType;
	@ApiModelProperty("经度")
	private Double lon;
	@ApiModelProperty("纬度")
	private Double lat;
	@ApiModelProperty("经度(转换后)")
	private Double lonc;
	@ApiModelProperty("纬度(转换后)")
	private Double latc;
	@ApiModelProperty("速度")
	private Integer speed;
	@ApiModelProperty("运动状态")
	private Integer run;
	@ApiModelProperty("方向")
	private Integer dir;
	@ApiModelProperty("状态")
	private String status;
	/** 告警 */
	@ApiModelProperty("告警")
	private String alarm;
	/** 扩展数据 */
	@ApiModelProperty("扩展数据")
	private String exData;
	/** 备注 */
	@ApiModelProperty("备注")
	private String remark;
	/**网关类型*/
	@ApiModelProperty("网关类型")
	private String gateType;
	/**至0前的速度*/
	@ApiModelProperty("至0前的速度")
	private Integer orginalSpeed;
	/** 定位方式描述 */
	@ApiModelProperty("定位方式描述")
	private String pointTypeDes;
	/** 设备类型id */
	@ApiModelProperty("设备类型id")
	private Integer machineType;
	@ApiModelProperty("acc状态 0：关, 1：开, -1:无")
	private Integer accStatus;
	/**acc时间*/
	@ApiModelProperty("acc时间")
	private long accTime;
	@ApiModelProperty("路径告警")
	private List<CarPathPlanAlarmPopUpVo> carPathPlanAlarmPopUpVos;
	@ApiModelProperty("S711L型号定位包特殊字段, 总里程（车机里程，车速里程，GPS里程）单位：km")
	private Double totalMileage;
	@ApiModelProperty("S711L型号定位包特殊字段, 总里程类型（1.车机里程 2.车速里程 3.GPS里程）")
	private Integer totalMileageType;
	@ApiModelProperty("S711L型号定位包特殊字段, vin码")
	private String vin;
	@ApiModelProperty("步数(手机定位字段)")
	private Integer stepNumber;
	@ApiModelProperty("场景(手机定位字段)1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线")
	private Integer sceneType;
	@ApiModelProperty("运动状态")
	private Integer runStatus;
}
