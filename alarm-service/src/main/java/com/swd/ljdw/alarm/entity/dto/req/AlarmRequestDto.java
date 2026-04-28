package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class AlarmRequestDto {

    @ApiModelProperty("设备id")
    private Long carId;

    @ApiModelProperty("开关状态枚举，0：关闭停车模式（关闭位移报警），1：启用停车模式（打开位移报警）")
    private Integer openStatus;

}
