package com.swd.ljdw.device.entity.dto.mid;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 15:45
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CarAlarmSwitchDto {

    @ApiModelProperty(value = "车辆id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    @ApiModelProperty(value = "告警类型")
    private Integer type;
    @ApiModelProperty(value = "开关")
    private Boolean isOpen;
    @ApiModelProperty(value = "值")
    private String value;

}
