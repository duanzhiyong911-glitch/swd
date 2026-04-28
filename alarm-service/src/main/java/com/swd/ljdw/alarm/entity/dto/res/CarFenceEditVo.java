package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 车辆电子围栏编辑VO
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -11-15 14:57:56
 */
@ApiModel(value="CarFenceEditVO", description="电子围栏编辑VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarFenceEditVo {
	/**车辆电子围栏id*/
	@ApiModelProperty(value = "车辆电子围栏id")
	private Long carFenceId;
	/**
	 * 对象id
	 */
	@ApiModelProperty(value = "对象id")
	private Long objectId;
	/**
	 * 对象类型 1.组织 2.部门 3.个人
	 */
	@ApiModelProperty(value = "对象类型")
	private Integer objectType;
	/**围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域*/
	@ApiModelProperty(value = "围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域")
	private Integer type;
	/**围栏名称*/
	@ApiModelProperty(value = "围栏名称")
	private String name;
	/**半径*/
	@ApiModelProperty(value = "半径")
	private Integer radius;
	/**经纬度点*/
	@ApiModelProperty(value = "经纬度点")
	private String points;
	/**进入告警*/
	@ApiModelProperty(value = "进入告警")
	private Boolean inSwitch;
	/**出去告警*/
	@ApiModelProperty(value = "出去告警")
	private Boolean outSwitch;
	/**备注*/
	@ApiModelProperty(value = "备注")
	private String remark;
	/**围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效*/
	@ApiModelProperty(value = "围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效")
	private Integer fenceType;
	/**是否推给下级的用户及设备*/
	@ApiModelProperty(value = "是否推给下级的用户及设备")
	private Boolean pushSubFlag;
	/**绑定车辆数*/
	@ApiModelProperty(value = "绑定车辆数")
	private Integer carNum=0;
	/**是否绑定车辆*/
	@ApiModelProperty(value = "是否绑定车辆")
	private Boolean boundCar;

	/**行政区域code*/
	@ApiModelProperty(value = "行政区域code")
	private String adcode;

	/**区域完整名称*/
	@ApiModelProperty(value = "区域完整名称")
	private String areaName;

	@ApiModelProperty(value = "所属部门名称")
	private String deptName;

	@ApiModelProperty(value = "创建时间", example = "yyyy-MM-dd HH:mm:ss UTC")
	private String createTime;

	/**
	 * 是否属于公有围栏：1.是 0.否
	 */
	@ApiModelProperty(value = "是否属于公有围栏：1.是 0.否")
	private Integer publicFlag;

	/**
	 * 隶属平台：0.立即定位 1.汽车金融
	 */
	@ApiModelProperty(value = "隶属平台：0.立即定位 1.汽车金融")
	private Integer platform;

	@ApiModelProperty(value = "是否支持出围栏断油电：0.否 1.是")
	private Integer isSupportControlPoil;

	@ApiModelProperty(value = "原始坐标点（wgs84）")
	private String sourcePoints;
}
