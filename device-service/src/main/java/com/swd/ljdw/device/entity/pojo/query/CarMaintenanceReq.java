package com.swd.ljdw.device.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;

/**
 *
 * 
 * @author saiuna
 * @date 2021-04-12 15:33:47
 */
public class CarMaintenanceReq extends CommonBaseReq {

	/**
	 * 车辆编号
	 */
	@ApiModelProperty(value = "车辆编号")
	private Long carId;
	/**
	 * 设备名称
	 */
	@ApiModelProperty(value = "设备名称")
	private String machineName;

	/**
	 * 是否通知 1 邮箱通知+站内通知，0： 仅在站内通知
	 */
	@ApiModelProperty(value = "是否开启通知（默认为站内信），开启则额外进行邮件通知")
	private Boolean notice;
	/**
	 * 是否禁用 1禁用 0 否
	 */
	@ApiModelProperty(value = "是否禁用，默认为false")
	private Boolean disable;

	/**是否有效，保养里程有且有效， 或保养日期有且有效*/
	@ApiModelProperty(value = "是否有效，超过了指定里程 及 指定提醒日期则视为失效，默认false")
	private Boolean invalid;

	@ApiModelProperty(value = "目标用户编号(默认自身)")
	private Long targetUserId;


	@ApiModelProperty(value = "状态：0启用、1关闭、2已预警、3已失效")
	private Integer maintenanceStatus;

	@ApiModelProperty(value = "类型：0综合；1里程；2日期")
	private Integer type;

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getMaintenanceStatus() {
		return maintenanceStatus;
	}

	public void setMaintenanceStatus(Integer maintenanceStatus) {
		this.maintenanceStatus = maintenanceStatus;
	}



	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	public Boolean getNotice() {
		return notice;
	}

	public void setNotice(Boolean notice) {
		this.notice = notice;
	}

	public Boolean getDisable() {
		return disable;
	}

	public void setDisable(Boolean disable) {
		this.disable = disable;
	}

	public Boolean getInvalid() {
		return invalid;
	}

	public void setInvalid(Boolean invalid) {
		this.invalid = invalid;
	}

	public Long getTargetUserId() {
		return targetUserId;
	}

	public void setTargetUserId(Long targetUserId) {
		this.targetUserId = targetUserId;
	}
}
