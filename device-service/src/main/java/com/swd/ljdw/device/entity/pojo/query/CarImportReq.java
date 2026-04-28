package com.swd.ljdw.device.entity.pojo.query;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 导入批次
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("设备导入列表或数量请求实体")
public class CarImportReq extends TimeRangePageDto {
	@ApiModelProperty("操作客户id")
	private Long operateEntId;
	@ApiModelProperty("目标客户id")
	private Long targetEntId;
	@ApiModelProperty(value = "版本类型 1：标准版 2：基础版 3:专业版 4:视频版")
	private Integer packVersion;
	@ApiModelProperty("是否包含下级, 1:包含 0:不包含 不传默认包含")
	private Integer subFlag;
}
