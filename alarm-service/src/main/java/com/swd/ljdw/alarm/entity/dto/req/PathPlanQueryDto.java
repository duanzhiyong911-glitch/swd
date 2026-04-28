package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PathPlanQueryDto extends PageDto {
    @ApiModelProperty(value = "线路名称")
    private String name;
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;
}
