package com.swd.ljdw.device.entity.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 *
 * 
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("设备导入详情响应实体")
public class CarImportDetailResDto implements Serializable {
	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty("导入id")
	private Long importId;

	@ApiModelProperty("imei")
	private String imei;

	@ApiModelProperty("设备类型")
	private Integer machineTypeId;

	@ApiModelProperty("设备类型名称")
	private String machineTypeName;

	@ApiModelProperty("设备名称")
	private String machineName;
}
