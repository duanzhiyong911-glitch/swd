package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.commons.pojo.business.PageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("销售详情请求实体")
public class CarSaleDetailReq extends PageDto {

	@ApiModelProperty(value = "批次号", required = true)
	private Long saleId;

	@ApiModelProperty(value = "imei")
	private String imei;

	@ApiModelProperty(value = "设备类型编号")
	private Integer machineTypeId;

	@ApiModelProperty("设备名称")
	private String machineName;
}
