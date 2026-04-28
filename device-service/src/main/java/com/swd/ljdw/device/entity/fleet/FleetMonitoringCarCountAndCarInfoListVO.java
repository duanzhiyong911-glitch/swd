package com.swd.ljdw.device.entity.fleet;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetMonitoringCarCountAndCarInfoListVO {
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
    @JsonIgnore
    @ApiModelProperty(value = "imei", hidden = true)
    private String imei;
    @JsonIgnore
    @ApiModelProperty(value = "百公里油耗", hidden = true)
    private Double fuelConsumption;
    @JsonIgnore
    @ApiModelProperty(value = "数据总条数", hidden = true)
    private Integer total;

    public FleetMonitoringCarCountAndCarInfoListVO(){
        carStatus = new FleetMonitorCarStatusDto(0,0,0,0);
    }
}
