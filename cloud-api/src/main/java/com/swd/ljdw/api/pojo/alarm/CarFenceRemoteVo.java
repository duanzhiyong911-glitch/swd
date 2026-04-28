package com.swd.ljdw.api.pojo.alarm;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 电子围栏
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -11-15 14:58:21
 */
@ApiModel
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarFenceRemoteVo {

	/**
	 * 车辆电子围栏id
	 */
	@ApiModelProperty(value = "车辆id")
	private Long carFenceId;

	/**
	 * 创建用户id
	 */
	@ApiModelProperty(value = "创建用户id")
	private Long userId;

	/**
	 * The User type.
	 */
	@ApiModelProperty(value = "用户类型")
	private Integer userType;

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
	 * 数量
	 */
	@ApiModelProperty(value = "行数",required = true)
	private Integer rowCount = 20;

	/**
	 * 页码
	 */
	@ApiModelProperty(value = "页码",required = true)
	private Integer pageNO = 1;

	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	private String startTime;

	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private String endTime;

	/**
	 * 偏移量
	 */
	@ApiModelProperty(value = "偏移量")
	private Integer offset;

}
