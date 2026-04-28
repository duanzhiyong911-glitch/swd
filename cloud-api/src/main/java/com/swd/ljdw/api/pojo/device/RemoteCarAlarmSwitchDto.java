package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zcone
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarAlarmSwitchDto {

    @ApiModelProperty(value = "车辆id")
    private Long carId;
    @ApiModelProperty(value = "告警类型")
    private Integer type;
    @ApiModelProperty(value = "开关")
    private Boolean isOpen;
    @ApiModelProperty(value = "值")
    private String value;

}
