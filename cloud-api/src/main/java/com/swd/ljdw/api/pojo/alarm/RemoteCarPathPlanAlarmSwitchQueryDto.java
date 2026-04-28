package com.swd.ljdw.api.pojo.alarm;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class RemoteCarPathPlanAlarmSwitchQueryDto {
    @ApiModelProperty(value = "线路id")
    private Long pathPlanId;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "告警开关")
    private Integer mainSwitch;

    @ApiModelProperty(value = "用户id")
    private Long userId;
}
