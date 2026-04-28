package com.swd.ljdw.device.entity.pojo.query;


import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString
@ApiModel("销售记录请求实体")
public class CarSaleReq extends TimeRangePageDto {

	/**
	 * 操作者编号
	 */
	@ApiModelProperty("操作客户id")
	private Long operateEntId;

	/**
	 * 目标用户
	 */
	@ApiModelProperty("目标客户id")
	private Long targetEntId;

	@ApiModelProperty("是否包含下级")
	private Boolean subFlag;
}
