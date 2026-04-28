package com.swd.ljdw.device.entity.pojo.query;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 *
 * 车辆转移
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("转移记录请求实体")
public class CarTransferReq extends TimeRangePageDto {
	@ApiModelProperty("操作客户id")
	private Long operateEntId;

	@ApiModelProperty("目标客户id")
	private Long targetEntId;

	@ApiModelProperty("是否包含下级")
	private Boolean subFlag;
}
