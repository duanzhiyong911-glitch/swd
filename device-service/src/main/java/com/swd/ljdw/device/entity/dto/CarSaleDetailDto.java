package com.swd.ljdw.device.entity.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Data
@ApiModel("销售记录详情响应实体")
public class CarSaleDetailDto implements Serializable {
	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty("批次id")
	private Long saleId;

	@ApiModelProperty("imei")
	private String imei;

	@ApiModelProperty("设备类型id")
	private Integer machineTypeId;

	@ApiModelProperty("设备类型名称")
	private String machineTypeName;
	/**
	 * 设备名称
	 */
	@ApiModelProperty("设备名称")
	private String machineName;
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty("原客户id")
	private Long originEntId;

	/**
	 * 原归属用户账号
	 */
	@ApiModelProperty("原客户名称")
	private String originEntName;
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty("原客户账号id")
	private Long originAdminId;
	/**
	 * 原归属用户名称
	 */
	@ApiModelProperty("原客户账号名称")
	private String originAdminName;
}
