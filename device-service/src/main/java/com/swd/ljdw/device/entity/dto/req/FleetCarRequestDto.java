package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetCarRequestDto {

    @ApiModelProperty("设备id")
    private Long carId;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("车标图标id")
    private Integer carType;

    @ApiModelProperty("车牌")
    private String carNO;

    @ApiModelProperty("百公里油耗")
    private Double fuelConsumption;

    @ApiModelProperty("总里程(米)")
    private Integer totalMileage;

}
