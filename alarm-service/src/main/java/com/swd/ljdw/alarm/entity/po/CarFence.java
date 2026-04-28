package com.swd.ljdw.alarm.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 车辆电子围栏
 * @author Leon 
 * 2018年8月8日 下午9:44:36
 */
@Data
@TableName("tCarFence")
public class CarFence {
	/**车辆电子围栏id*/
	@ApiModelProperty(value = "车辆电子围栏id")
	@NotNull
	@TableId(value = "carFenceId", type = IdType.AUTO)
	private Long carFenceId;
	/**
	 * 对象id
	 */
	@NotNull
	@TableField("objectId")
	@ApiModelProperty(value = "对象id")
	private Long objectId;
	/**
	 * 对象类型 1.组织 2.部门 3.个人
	 */
	@ApiModelProperty(value = "对象类型")
	@NotNull
	@TableField("objectType")
	private Integer objectType;
	/**围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域*/
	@ApiModelProperty(value = "围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域")
	@NotNull
	@TableField("type")
	private Integer type;
	/**围栏名称*/
	@ApiModelProperty(value = "围栏名称")
	@NotNull
	@TableField("name")
	private String name;
	/**半径*/
	@ApiModelProperty(value = "半径")
	@NotNull
	@TableField("radius")
	private Integer radius;
	/**经纬度点*/
	@NotNull
	@ApiModelProperty(value = "经纬度点")
	@TableField("points")
	private String points;
	/**进入告警*/
	@NotNull
	@ApiModelProperty(value = "进入告警")
	@TableField("inSwitch")
	private Boolean inSwitch;
	/**出去告警*/
	@ApiModelProperty(value = "出去告警")
	@NotNull
	@TableField("outSwitch")
	private Boolean outSwitch;
	/**备注*/
	@ApiModelProperty(value = "备注")
	@TableField("remark")
	private String remark;
	/**围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效*/
	@ApiModelProperty(value = "围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效")
	@TableField("fenceType")
	private Integer fenceType;
	/**是否推给下级的用户及设备*/
	@ApiModelProperty(value = "是否推给下级的用户及设备")
	@TableField("pushSubFlag")
	private Boolean pushSubFlag;
	/**绑定车辆数*/
	@ApiModelProperty(value = "绑定车辆数")
	@TableField(insertStrategy = FieldStrategy.NEVER)
	private Integer carNum=0;
	/**是否绑定车辆*/
	@ApiModelProperty(value = "是否绑定车辆")
	@TableField(insertStrategy = FieldStrategy.NEVER)
	private Boolean boundCar;

	/**行政区域code*/
	@ApiModelProperty(value = "行政区域code")
	@TableField("adcode")
	private String adcode;

	/**区域完整名称*/
	@ApiModelProperty(value = "区域完整名称")
	@TableField("areaName")
	private String areaName;

	@ApiModelProperty(value = "所属客户名字名称")
	@TableField(insertStrategy = FieldStrategy.NEVER)
	private String customName;

	@ApiModelProperty(value = "创建时间", example = "yyyy-MM-dd HH:mm:ss UTC")
	@TableField("createTime")
	private String createTime;

	/**
	 * @deprecated 汽车金融专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "是否属于公有围栏：1.是 0.否")
	@NotNull
	@TableField("publicFlag")
	private Integer publicFlag;

	/**
	 * @deprecated 汽车金融专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "隶属平台：0.立即定位 1.汽车金融")
	@NotNull
	@TableField("platform")
	private Integer platform;

	@ApiModelProperty(value = "是否支持出围栏断油电：0.否 1.是")
	@NotNull
	@TableField("isSupportControlPoil")
	private Integer isSupportControlPoil;

	@ApiModelProperty(value = "原始坐标点（wgs84）")
	@TableField(insertStrategy = FieldStrategy.NEVER)
	private String sourcePoints;

	@ApiModelProperty ("围栏限速开关 1打开 0关闭")
	@TableField("speedLimitSwitch")
	private Integer speedLimitSwitch;

	@ApiModelProperty ("围栏限速大小 单位km/h")
	@TableField("speedLimit")
	private BigDecimal speedLimit;

}
