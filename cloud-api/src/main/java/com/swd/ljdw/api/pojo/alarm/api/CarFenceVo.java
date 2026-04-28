package com.swd.ljdw.api.pojo.alarm.api;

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
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value="CarFenceVo", description="电子围栏VO")
public class CarFenceVo extends OldBaseReqVO {

	/**
	 * 车辆电子围栏id
	 */
	@ApiModelProperty(value = "车辆id")
	private Integer carFenceId;

	@ApiModelProperty(value = "对象id,所属组织/部门/个人id", hidden = true)
	private Long objectId;

	@ApiModelProperty(value = "对象类型（1：组织 2:部门 3：个人）", hidden = true)
	private Integer objectType;

	/**
	 * 围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域
	 */
	@ApiModelProperty(value = "围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域")
	private List<Integer> types;

	/**
	 * 版本控制， 2.3版本可获取所有类型的围栏，之前的 Android/IOS 2.2.0以及之后需携带version 2.2.0
	 */
	@ApiModelProperty(value = "版本控制， 2.3版本可获取所有类型的围栏",required = true)
	private String version;
	/**
	 * The Map type.
	 */
	@ApiModelProperty(value = "地图类型",required = true)
	private Integer mapType;
	/**
	 * The Car id.
	 */
	@ApiModelProperty(value = "车辆id")
	private Long carId;
	/**
	 * 围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效
	 */
	@ApiModelProperty(value = "围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效")
	private Integer fenceType;
	/**
	 * The Name.
	 */
	@ApiModelProperty(value = "围栏名称")
	private String name;

	/**
	 * @deprecated C端专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "圈子id （2.0 新增）")
    private Long circleId;

	/**
	 * @deprecated C端专用，标记废弃
	 */
	@Deprecated
    @ApiModelProperty(value = "0 : 默认 1：家 2学校 3 公司")
    private Integer sceneType;
	
	@ApiModelProperty(value = "token, 仅用于对外api")
	private String token;

}
