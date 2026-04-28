package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

/**
 * 车辆电子围栏
 * @author Leon 
 * 2018年8月8日 下午9:44:36
 */
public class CarFenceVo {
	/**车辆电子围栏id*/
	@ApiModelProperty(value = "车辆电子围栏id")
	private Long carFenceId;
	/**创建用户id*/
	@ApiModelProperty(value = "用户id")
	private Long userId;

	@ApiModelProperty(value = "用户类型")
	private Integer userType;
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

	@ApiModelProperty(value = "用户名称")
	private String userName;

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

	@ApiModelProperty(value = "是否支持出围栏断油电：0.否 1.是")
	private Integer isSupportControlPoil;

	@ApiModelProperty(value = "原始坐标点（wgs84）")
	private String sourcePoints;


	@ApiModelProperty (value = "围栏限速开关 1打开 0关闭", required = true)
	private Integer speedLimitSwitch;

	@ApiModelProperty (value = "围栏限速大小 单位km/h 或者 英里/h", required = true)
	private BigDecimal speedLimit;

	public BigDecimal getSpeedLimit () {

		return speedLimit;
	}

	public void setSpeedLimit (BigDecimal speedLimit) {

		this.speedLimit = speedLimit;
	}

	public Integer getSpeedLimitSwitch () {

		return speedLimitSwitch;
	}

	public void setSpeedLimitSwitch (Integer speedLimitSwitch) {

		this.speedLimitSwitch = speedLimitSwitch;
	}

	public Long getCarFenceId() {
		return carFenceId;
	}

	public void setCarFenceId(Long carFenceId) {
		this.carFenceId = carFenceId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getRadius() {
		return radius;
	}

	public void setRadius(Integer radius) {
		this.radius = radius;
	}

	public String getPoints() {
		return points;
	}

	public void setPoints(String points) {
		this.points = points;
	}

	public Boolean getInSwitch() {
		return inSwitch;
	}

	public void setInSwitch(Boolean inSwitch) {
		this.inSwitch = inSwitch;
	}

	public Boolean getOutSwitch() {
		return outSwitch;
	}

	public void setOutSwitch(Boolean outSwitch) {
		this.outSwitch = outSwitch;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
	
	public Integer getFenceType() {
		return fenceType;
	}

	public void setFenceType(Integer fenceType) {
		this.fenceType = fenceType;
	}

	public Boolean getPushSubFlag() {
		return pushSubFlag;
	}

	public void setPushSubFlag(Boolean pushSubFlag) {
		this.pushSubFlag = pushSubFlag;
	}

	public Integer getCarNum() {
		return carNum;
	}

	public void setCarNum(Integer carNum) {
		this.carNum = carNum;
	}
	
	public Boolean getBoundCar() {
		return boundCar;
	}

	public void setBoundCar(Boolean boundCar) {
		this.boundCar = boundCar;
	}

	public String getAdcode() {
		return adcode;
	}

	public void setAdcode(String adcode) {
		this.adcode = adcode;
	}

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	/**
	 * @deprecated 汽车金融专用，标记废弃
	 */
	@Deprecated
	public Integer getPublicFlag() {
		return publicFlag;
	}

	/**
	 * @deprecated 汽车金融专用，标记废弃
	 */
	@Deprecated
	public void setPublicFlag(Integer publicFlag) {
		this.publicFlag = publicFlag;
	}

	/**
	 * @deprecated 汽车金融专用，标记废弃
	 */
	@Deprecated
	public Integer getPlatform() {
		return platform;
	}

	/**
	 * @deprecated 汽车金融专用，标记废弃
	 */
	@Deprecated
	public void setPlatform(Integer platform) {
		this.platform = platform;
	}

	public Integer getIsSupportControlPoil() {
		return isSupportControlPoil;
	}

	public void setIsSupportControlPoil(Integer isSupportControlPoil) {
		this.isSupportControlPoil = isSupportControlPoil;
	}

	public String getSourcePoints() {
		return sourcePoints;
	}

	public void setSourcePoints(String sourcePoints) {
		this.sourcePoints = sourcePoints;
	}

	@Override
	public String toString() {
		return "CarFence [" +
				"carFenceId=" + carFenceId +
				", userId=" + userId +
				", userType=" + userType +
				", type=" + type +
				", name=" + name +
				", radius=" + radius +
				", points=" + points +
				", inSwitch=" + inSwitch +
				", outSwitch=" + outSwitch +
				", remark=" + remark +
				", fenceType=" + fenceType +
				", pushSubFlag=" + pushSubFlag +
				", carNum=" + carNum +
				", boundCar=" + boundCar +
				", publicFlag=" + publicFlag +
				", platform=" + platform +
				", isSupportControlPoil=" + isSupportControlPoil +
				"]";
	}


}
