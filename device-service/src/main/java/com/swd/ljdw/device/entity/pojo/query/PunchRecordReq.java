package com.swd.ljdw.device.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;

/**
 * 打卡统计
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
public class PunchRecordReq extends CommonBaseReq {

	@ApiModelProperty(value = "车辆ID")
	private Long carId;

	@ApiModelProperty(value = "设备IMEI")
	private String imei;

	@ApiModelProperty(value = "打卡类型，0: 上班；1: 下班")
	private Integer type;

	@ApiModelProperty(value = "状态，0：正常，1: 早退，2: 迟到，默认0")
	private Integer state;

	@ApiModelProperty(value = "地图类型")
	private Integer mapType;

	@ApiModelProperty(value = "分组编号")
	private Integer groupId;

	@ApiModelProperty(value = "目标用户ID")
	private Long targetUserId;

	@ApiModelProperty(value = "是否显示地址信息")
	private Boolean addressFlag;

	@ApiModelProperty(value = "是否包含下级")
	private Boolean subFlag;



	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getState() {
		return state;
	}

	public void setState(Integer state) {
		this.state = state;
	}

	public Integer getMapType() {
		return mapType;
	}

	public void setMapType(Integer mapType) {
		this.mapType = mapType;
	}

	public Integer getGroupId() {
		return groupId;
	}

	public void setGroupId(Integer groupId) {
		this.groupId = groupId;
	}

	public Long getTargetUserId() {
		return targetUserId;
	}

	public void setTargetUserId(Long targetUserId) {
		this.targetUserId = targetUserId;
	}

	public Boolean getAddressFlag() {
		return addressFlag;
	}

	public void setAddressFlag(Boolean addressFlag) {
		this.addressFlag = addressFlag;
	}

	public Boolean getSubFlag() {
		return subFlag;
	}

	public void setSubFlag(Boolean subFlag) {
		this.subFlag = subFlag;
	}
}
