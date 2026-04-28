package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ResetPlatformReqDto {

    @ApiModelProperty(value = "设备IMEI列表")
    private List<String> imeis;

    @ApiModelProperty(value = "平台时间")
    private String platformTime;

    @ApiModelProperty(value = "年份")
    private Integer year;
}
