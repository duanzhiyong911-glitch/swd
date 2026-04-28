package com.swd.ljdw.api.pojo.alarm;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2023/8/3
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CarAlarmSwitchDto {
    /** 车辆id */
    @ApiModelProperty(value = "车辆id, 不能为空")
    private Long carId;
    /** 告警类型 */
    @ApiModelProperty(value = "告警类型, 不能为空")
    private Integer type;
    /** 开关 */
    @ApiModelProperty(value = "开关, 不能为空")
    private Boolean isOpen;
    /** 值 */
    @ApiModelProperty(value = "值")
    private String value;
}
