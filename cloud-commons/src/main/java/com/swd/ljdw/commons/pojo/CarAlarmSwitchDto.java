package com.swd.ljdw.commons.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarAlarmSwitchDto {
    /** 车辆id */
    @ApiModelProperty(value = "车辆id")
    private Long carId;
    /** 告警类型 */
    @ApiModelProperty(value = "告警类型")
    private Integer type;
    /** 开关 */
    @ApiModelProperty(value = "开关")
    private Boolean isOpen;
    /** 值 */
    @ApiModelProperty(value = "值")
    private String value;
}