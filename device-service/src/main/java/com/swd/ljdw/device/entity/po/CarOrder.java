package com.swd.ljdw.device.entity.po;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *  @author gsb
 */
@Data
public class CarOrder {

	@ApiModelProperty(value = "车辆编号")
	private Long carId;

	@ApiModelProperty(value = "设备类型ID")
	private Integer machineTypeId;

	@ApiModelProperty(value = "订单编号")
	private Integer orderId;

	@ApiModelProperty(value = "状态数据")
	private String stateData;
}
