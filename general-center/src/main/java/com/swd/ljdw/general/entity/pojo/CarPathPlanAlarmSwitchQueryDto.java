package com.swd.ljdw.general.entity.pojo;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CarPathPlanAlarmSwitchQueryDto extends TimeRangePageDto {
    @ApiModelProperty(value = "线路id")
    private Long pathPlanId;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "告警开关")
    private Integer mainSwitch;

    @ApiModelProperty(value = "用户id")
    private Long userId;

}
