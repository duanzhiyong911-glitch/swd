package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OilCutRequestDto {

    @ApiModelProperty("设备id")
    private Long carId;

    @ApiModelProperty("开关状态枚举，0锁定，1解锁")
    private Integer openStatus;

}
