package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * 
 * @author saiuna
 * @date 2021-04-12 15:33:47
 */
@Data
public class CarMaintenanceReqDto extends CommonBaseReq {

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
}
