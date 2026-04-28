package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CarPathPlanAlarmDTO extends PageDto {
    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "路线id")
    private Long pathPlanId;

    @ApiModelProperty(value = "告警类型")
    private Integer alarmType;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "导出方式 0：pdf 1:excel")
    private Integer exportType;

    @ApiModelProperty(value = "企业ID")
    private Long entId;

}
