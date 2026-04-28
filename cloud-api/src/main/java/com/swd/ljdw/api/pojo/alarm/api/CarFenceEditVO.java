package com.swd.ljdw.api.pojo.alarm.api;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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
public class CarFenceEditVO {
	/**
	 * 车辆电子围栏id
	 */
	@ApiModelProperty(value = "车辆电子围栏id，编辑必填")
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
	@ApiModelProperty(value = "围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域，新增必填")
	private Integer type;
	/**
	 * 围栏名称
	 */
	@ApiModelProperty(value = "围栏名称",required = true)
	private String name;
	/**
	 * 半径
	 */
	@ApiModelProperty(value = "半径,圆形围栏必填")
	private Integer radius;
	/**
	 * 经纬度点
	 */
	@ApiModelProperty(value = "经纬度点，新增必填")
	private String points;
	/**
	 * 进入告警
	 */
	@ApiModelProperty(value = "进入告警开关",required = true)
	private Boolean inSwitch;
	/**
	 * 出去告警
	 */
	@ApiModelProperty(value = "出去告警关闭",required = true)
	private Boolean outSwitch;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效
	 */
	@ApiModelProperty(value = "围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效")
	private Integer fenceType;
	/**
	 * 是否推给下级的用户及设备
	 */
	@ApiModelProperty(value = "是否推给下级的用户及设备")
	private Boolean pushSubFlag;
	/**
	 * 绑定车辆数
	 */
	@ApiModelProperty(value = "绑定车辆数")
	private Integer carNum=0;

	/**
	 * 行政区域code
	 */
	@ApiModelProperty(value = "行政区域code")
	private String adcode;

	/**
	 * 区域完整名称
	 */
	@ApiModelProperty(value = "区域完整名称")
	private String areaName;

	/**
	 * The Create time.
	 */
	@ApiModelProperty(value = "创建时间", example = "yyyy-MM-dd HH:mm:ss UTC")
	private String createTime;

	/**
	 * @deprecated 汽车金融专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "是否属于公有围栏：1.是 0.否")
	private Integer publicFlag;

	/**
	 * @deprecated 汽车金融专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "隶属平台：0.立即定位 1.汽车金融")
	private Integer platform;
	/**
	 * 地图类型
	 */
	@ApiModelProperty(value = "地图类型，新增必填")
	private Integer mapType;

	@ApiModelProperty(value = "是否支持围栏断油电：0.否 1.支持出围栏断油电 2.支持入围栏断油电")
	private Integer isSupportControlPoil;


	@ApiModelProperty(value = "1:设备围栏，2手机定位围栏")
	private Integer fenceDeviceType = 1;

	@ApiModelProperty(value = "设备id")
	private Long carId;

	@ApiModelProperty(value = "是否开启围栏限速：0.否 1.开启")
	private Integer openFenceSpeedLimit = 0;

	@ApiModelProperty(value = "围栏限速：20/50/65/80/100km/h", notes = "默认限速为20km/h")
	private Integer fenceLimitSpeed;

	/**
	 * @deprecated C端专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "是否可用 1:可用 0 ：禁用")
	private Integer isEnable;

	/**
	 * @deprecated C端专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "关联设备id")
	private List<Long> relateDeviceIds;

	/**
	 * @deprecated C端专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "取消关联设备id")
	private List<Long> cancelRelateDeviceIds;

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
	@ApiModelProperty(value = "场景类型 0 : 默认 1：家 2学校 3 公司")
	private Integer sceneType;


}
