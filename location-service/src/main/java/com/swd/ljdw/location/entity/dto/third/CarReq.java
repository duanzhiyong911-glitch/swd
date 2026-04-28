package com.swd.ljdw.location.entity.dto.third;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CarReq extends CommonBaseReq {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "设备IMEI号")
    private String imei;

    @ApiModelProperty(value = "目标用户id")
    private Long targetUserId;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "所属客户名")
    private String userName;
}
