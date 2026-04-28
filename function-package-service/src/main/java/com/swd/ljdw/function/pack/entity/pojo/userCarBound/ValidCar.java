package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ValidCar {

    @ApiModelProperty("设备是否绑定：0.未绑定 1.已绑定")
    private Integer validCar;
}
