package com.swd.ljdw.device.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class FleetMonitoringCarInfoResp implements Serializable {
    @ApiModelProperty("设备状态枚举")
    private Integer statusType;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("设备扩展字段")
    private CarExData exData;
    @ApiModelProperty("设备状态")
    private FleetMonitorCarStatusDto carStatus;
    @ApiModelProperty("当前行驶里程（米）")
    private Integer currentMileages;
    @ApiModelProperty("总持续时间（秒）")
    private Long allDuration;
    @ApiModelProperty("当前行程持续时间（秒）")
    private Long currentDuration;
    @ApiModelProperty("车辆类型")
    private Integer carType;
    @ApiModelProperty("设备类型")
    private Integer machineType;
    public FleetMonitoringCarInfoResp() {
        carStatus = new FleetMonitorCarStatusDto(0,0,0,0);
    }
}
