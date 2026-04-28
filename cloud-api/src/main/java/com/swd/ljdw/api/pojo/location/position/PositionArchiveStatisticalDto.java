package com.swd.ljdw.api.pojo.location.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 里程数据统计
 * @author: yanliang
 * @create: 2025-09-28 11:35
 **/
@Data
@Accessors (chain = true)
public class PositionArchiveStatisticalDto {

	@ApiModelProperty (value = "运动设备数")
	private Long deviceCount;

	@ApiModelProperty (value = "运动里程数")
	private Integer totalMileage;

	@ApiModelProperty (value = "统计时间 格式：yyyy-MM-dd")
	private String statTime;
}
