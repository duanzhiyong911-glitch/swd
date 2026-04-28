package com.swd.ljdw.api.pojo.alarm.api;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 车辆电子围栏
 * @author Leon 
 * 2018年8月8日 下午9:44:36
 */
@Data
@ToString
public class RemoteCarFence {
	/**车辆电子围栏id*/
	@ApiModelProperty(value = "车辆电子围栏id")
	@TableId(value = "carFenceId", type = IdType.ASSIGN_ID)
	private Integer carFenceId;
	/**创建用户id*/
	@ApiModelProperty(value = "用户id")
	@TableField(value = "userId")
	private Long userId;

	@ApiModelProperty(value = "用户类型")
	@TableField(value = "userType")
	private Integer userType;
	/**围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域*/
	@ApiModelProperty(value = "围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域")
	@TableField(value = "type")
	private Integer type;
	/**围栏名称*/
	@ApiModelProperty(value = "围栏名称")
	@TableField(value = "name")
	private String name;
	/**半径*/
	@ApiModelProperty(value = "半径")
	@TableField(value = "radius")
	private Integer radius;
	/**经纬度点*/
	@ApiModelProperty(value = "经纬度点")
	@TableField(value = "points")
	private String points;
	/**进入告警*/
	@ApiModelProperty(value = "进入告警")
	@TableField(value = "inSwitch")
	private Boolean inSwitch;
	/**出去告警*/
	@ApiModelProperty(value = "出去告警")
	@TableField(value = "outSwitch")
	private Boolean outSwitch;
	/**备注*/
	@ApiModelProperty(value = "备注")
	@TableField(value = "remark")
	private String remark;
	/**围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效*/
	@ApiModelProperty(value = "围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效")
	@TableField(value = "fenceType")
	private Integer fenceType;
	/**是否推给下级的用户及设备*/
	@ApiModelProperty(value = "是否推给下级的用户及设备")
	@TableField(value = "pushSubFlag")
	private Boolean pushSubFlag;
	/**绑定车辆数*/
	@ApiModelProperty(value = "绑定车辆数")
	@TableField(exist = false)
	private Integer carNum=0;
	/**是否绑定车辆*/
	@ApiModelProperty(value = "是否绑定车辆")
	@TableField(exist = false)
	private Boolean boundCar;

	/**行政区域code*/
	@ApiModelProperty(value = "行政区域code")
	@TableField(value = "adcode")
	private String adcode;


	/**区域完整名称*/
	@ApiModelProperty(value = "区域完整名称")
	@TableField(value = "areaName")
	private String areaName;

	@ApiModelProperty(value = "用户名称")
	@TableField(exist = false)
	private String userName;

	@ApiModelProperty(value = "创建时间", example = "yyyy-MM-dd HH:mm:ss UTC")
	@TableField(value = "createTime")
	private String createTime;

	/**
	 * @deprecated C端专用，标记废弃
	 */
	@Deprecated
    @ApiModelProperty(value = "1：启用 0 禁用")
    @TableField(value = "isEnable")
    private Integer isEnable;

	/**
	 * @deprecated C端专用，标记废弃
	 */
	@Deprecated
    @ApiModelProperty(value = "已关联的用户/设备ID")
    @TableField(exist = false)
    private List<Long> associatedCarIds;

	/**
	 * @deprecated 汽车金融专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "是否属于公有围栏：1.是 0.否")
	@TableField(value = "publicFlag")
	private Integer publicFlag;

	/**
	 * @deprecated 汽车金融专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "隶属平台：0.立即定位 1.汽车金融")
	@TableField(value = "platform")
	private Integer platform;

	@ApiModelProperty(value = "是否支持出围栏断油电：0.否 1.支持出围栏断油电 2.支持入围栏断油电")
	@TableField(value = "isSupportControlPoil")
	private Integer isSupportControlPoil;

	@ApiModelProperty(value = "原始坐标点（wgs84）")
	@TableField(exist = false)
	private String sourcePoints;

	/**
	 * @deprecated C端专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "1:设备围栏，2手机定位围栏")
	@TableField(value = "fenceDeviceType")
	private Integer fenceDeviceType;

	@ApiModelProperty(value = "是否开启围栏限速：0.否 1.开启")
	@TableField(exist = false)
	private Integer openFenceSpeedLimit;


	@ApiModelProperty(value = "围栏限速：20/50/65/80/100km/h", notes = "默认限速为20km/h")
	@TableField(exist = false)
	private Double fenceLimitSpeed;

	/**
	 * @deprecated C端专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "群组ID")
	@TableField(value = "entityId")
	private Long entityId;

	/**
	 * @deprecated C端专用，标记废弃
	 */
	@Deprecated
	@ApiModelProperty(value = "场景类型 0 : 默认 1：家 2学校 3 公司")
	@TableField(value = "sceneType")
	private Integer sceneType;


}
