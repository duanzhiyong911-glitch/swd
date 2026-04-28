package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.commons.pojo.business.PageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 *
 * 
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("导入记录详情请求实体")
public class CarImportDetailReqDto extends PageDto {
	@ApiModelProperty("导入id")
	private Long importId;
	@ApiModelProperty("imei")
	private String imei;
	@ApiModelProperty("设备类型")
	private Integer machineTypeId;
	@ApiModelProperty("设备名称")
	private String machineName;
}
