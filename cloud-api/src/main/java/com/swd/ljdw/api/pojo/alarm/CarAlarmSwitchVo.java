package com.swd.ljdw.api.pojo.alarm;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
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
@ApiModel("设备告警开关响应实体")
public class CarAlarmSwitchVo {
    /** 车辆id */
    @ApiModelProperty(value = "设备id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    /** 告警类型 */
    @ApiModelProperty("告警类型")
    private Integer type;
    /** 开关 */
    @ApiModelProperty("开关")
    private Boolean isOpen;
    /** 值 */
    @ApiModelProperty("业务值")
    private String value;
}
