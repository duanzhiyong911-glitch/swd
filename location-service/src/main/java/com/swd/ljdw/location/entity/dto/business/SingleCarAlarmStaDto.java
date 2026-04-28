package com.swd.ljdw.location.entity.dto.business;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SingleCarAlarmStaDto {
    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("设备名")
    private String machineName;
    @ApiModelProperty("超速统计")
    private Integer overSpeedCount;
    @ApiModelProperty("告警统计")
    private Integer alarmCount;
    @ApiModelProperty("里程数")
    private Double mileage;
    @ApiModelProperty("设备型号id")
    private Integer machineTypeId;

}
