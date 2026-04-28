package com.swd.ljdw.api.pojo.alarm;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 车辆电子围栏
 * @author Leon 
 * 2018年8月8日 下午9:44:36
 */
@Data
public class RemoteCarFence {

	@ApiModelProperty(value = "车辆电子围栏id")
	private Long carFenceId;

	@ApiModelProperty(value = "对象id")
	private Long objectId;

	@ApiModelProperty(value = "对象类型")
	private Integer objectType;

	@ApiModelProperty(value = "围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域")
	private Integer type;

	@ApiModelProperty(value = "围栏名称")
	private String name;

	@ApiModelProperty(value = "半径")
	private Integer radius;

	@ApiModelProperty(value = "经纬度点")
	private String points;

	@ApiModelProperty(value = "进入告警")
	private Boolean inSwitch;

	@ApiModelProperty(value = "出去告警")
	private Boolean outSwitch;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效")
	private Integer fenceType;

	@ApiModelProperty(value = "是否推给下级的用户及设备")
	private Boolean pushSubFlag;

	@ApiModelProperty(value = "绑定车辆数")
	private Integer carNum=0;

	@ApiModelProperty(value = "是否绑定车辆")
	private Boolean boundCar;

	@ApiModelProperty(value = "行政区域code")
	private String adcode;

	@ApiModelProperty(value = "区域完整名称")
	private String areaName;

	@ApiModelProperty(value = "所属客户名字名称")
	private String customName;

	@ApiModelProperty(value = "创建时间", example = "yyyy-MM-dd HH:mm:ss UTC")
	private String createTime;

	@ApiModelProperty(value = "是否属于公有围栏：1.是 0.否")
	private Integer publicFlag;

	@ApiModelProperty(value = "隶属平台：0.立即定位 1.汽车金融")
	private Integer platform;

	@ApiModelProperty(value = "是否支持出围栏断油电：0.否 1.是")
	private Integer isSupportControlPoil;

	@ApiModelProperty(value = "原始坐标点（wgs84）")
	private String sourcePoints;

	@ApiModelProperty ("围栏限速开关 1打开 0关闭")
	private Integer speedLimitSwitch;

	@ApiModelProperty ("围栏限速大小 单位km/h")
	private BigDecimal speedLimit;

}
