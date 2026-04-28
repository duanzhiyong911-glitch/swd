package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 电子围栏
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -11-15 14:58:21
 */
@ApiModel(value="CarFenceVo", description="电子围栏VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class CarFenceDto extends OldBaseReqDto {

	@ApiModelProperty(value = "围栏ID")
	private Long carFenceId;

	@ApiModelProperty(value = "对象id,所属组织/部门/个人id")
	private Long objectId;

	@ApiModelProperty(value = "对象类型（1：组织 2:部门 3：个人）")
	private Integer objectType;

	@ApiModelProperty(value = "用户类型")
	private Integer userType;

	@ApiModelProperty(value = "围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域")
	private List<Integer> types;

	/**
	 * 版本控制， 2.3版本可获取所有类型的围栏，之前的 Android/IOS 2.2.0以及之后需携带version 2.2.0
	 */
	@ApiModelProperty(value = "版本控制， 2.3版本可获取所有类型的围栏",required = true)
	private String version;

	@ApiModelProperty(value = "地图类型",required = true)
	private Integer mapType;

	@ApiModelProperty(value = "车辆id")
	private Long carId;

	@ApiModelProperty(value = "围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效")
	private Integer fenceType;

	@ApiModelProperty(value = "围栏名称")
	private String name;

}
