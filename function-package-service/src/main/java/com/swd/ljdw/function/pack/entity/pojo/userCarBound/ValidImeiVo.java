package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ValidImeiVo {
    @ApiModelProperty("imei是否存在：1.是 0.否")
    private Integer validImei;
    @ApiModelProperty("车辆Id")
    private Long carId;
}
