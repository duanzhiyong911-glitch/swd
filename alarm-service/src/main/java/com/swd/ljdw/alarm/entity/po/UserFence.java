package com.swd.ljdw.alarm.entity.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 二押点
 * @author Leon 
 * 2018年8月8日 下午9:50:03
 */
@ApiModel(value = "UserFence对象", description = "二押点")
public class UserFence {
	/* 二押点id */
    @ApiModelProperty(value = "二押点id")
    private Integer userFenceId;
    /* 用户id */
    @ApiModelProperty(value = "用户id")
    private Long userId;
    /* 围栏类型 */
    @ApiModelProperty(value = "围栏类型")
    private Integer type;
    /* 二押点类型 */
    @ApiModelProperty(value = "二押点类型")
    private Integer userFenceType;
    /* 二押点名称 */
    @ApiModelProperty(value = "二押点名称")
    private String name;
    /* 半径 */
    @ApiModelProperty(value = "半径")
    private Integer radius;
    /* 经纬度点 */
    @ApiModelProperty(value = "经纬度点")
    private String points;
    /* 久留告警 */
    @ApiModelProperty(value = "久留告警")
    private Boolean stopSwitch;
    /* 进出告警 */
    @ApiModelProperty(value = "进出告警")
    private Boolean inOutSwitch;
    /* 是否停用 */
    @ApiModelProperty(value = "是否停用")
    private Boolean stop;
    /* 备注 */
	@ApiModelProperty(value = "备注")
	private String remark;

	public Integer getUserFenceId() {
		return userFenceId;
	}

	public void setUserFenceId(Integer userFenceId) {
		this.userFenceId = userFenceId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getUserFenceType() {
		return userFenceType;
	}

	public void setUserFenceType(Integer userFenceType) {
		this.userFenceType = userFenceType;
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

	public Boolean getStopSwitch() {
		return stopSwitch;
	}

	public void setStopSwitch(Boolean stopSwitch) {
		this.stopSwitch = stopSwitch;
	}

	public Boolean getInOutSwitch() {
		return inOutSwitch;
	}

	public void setInOutSwitch(Boolean inOutSwitch) {
		this.inOutSwitch = inOutSwitch;
	}

	public Boolean getStop() {
		return stop;
	}

	public void setStop(Boolean stop) {
		this.stop = stop;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	@Override
	public String toString() {
		return "UserFence [userFenceId=" + userFenceId + ", userId=" + userId + ", type=" + type + ", userFenceType=" + userFenceType + ", name=" + name + ", radius=" + radius + ", points=" + points + ", stopSwitch=" + stopSwitch + ", inOutSwitch="
				+ inOutSwitch + ", stop=" + stop + ", remark=" + remark + "]";
	}

}
