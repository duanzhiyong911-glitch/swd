package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetCarDto {

    @ApiModelProperty("设备id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    @ApiModelProperty("型号id")
    private Integer machineType;

    @ApiModelProperty("型号名称")
    private String machineTypeName;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("imei号")
    private String imei;

    @ApiModelProperty("iccid")
    private String iccid;

    @ApiModelProperty("车标图标id")
    private Integer carType;

    @ApiModelProperty("车牌")
    private String carNO;

    @ApiModelProperty("百公里油耗")
    private Double fuelConsumption;

    @ApiModelProperty("激活时间")
    private String activeTime;

    @ApiModelProperty("是否在线")
    private Integer online;

    @ApiModelProperty("定位信息")
    private FleetCarStatusDto carStatus;


}
