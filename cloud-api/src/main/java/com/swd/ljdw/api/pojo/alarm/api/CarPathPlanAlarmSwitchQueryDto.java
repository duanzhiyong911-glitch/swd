package com.swd.ljdw.api.pojo.alarm.api;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CarPathPlanAlarmSwitchQueryDto extends TimeRangePageDto {
    @ApiModelProperty(value = "线路id")
    private Long pathPlanId;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "告警开关")
    private Integer mainSwitch;

    @ApiModelProperty(value = "对象id")
    private Long objectId;

    @ApiModelProperty(value = "对象类型")
    private Integer objectType;
}
