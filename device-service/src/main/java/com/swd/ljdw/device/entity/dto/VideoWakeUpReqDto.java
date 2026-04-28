package com.swd.ljdw.device.entity.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class VideoWakeUpReqDto {

    @ApiModelProperty(value = "车辆id", example = "789")
    private Long carId;


}
