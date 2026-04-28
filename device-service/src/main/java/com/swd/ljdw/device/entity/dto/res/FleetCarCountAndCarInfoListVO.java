package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.swd.ljdw.device.entity.fleet.CarExData;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetCarCountAndCarInfoListVO {
    @ApiModelProperty("设备状态枚举（全部：0，运动：1，静止：2，超速：3，怠速：4，离线：5，到期：6，未激活：7）")
    private Integer statusType;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("设备类型")
    private Integer machineType;
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("设备扩展字段")
    private CarExData exData;
    @ApiModelProperty("设备状态")
    private FleetCarStatusDto carStatus;
    @ApiModelProperty("车辆类型")
    private Integer carType;
    @JsonIgnore
    @ApiModelProperty(value = "imei", hidden = true)
    private String imei;
    @JsonIgnore
    @ApiModelProperty(value = "百公里油耗", hidden = true)
    private Double fuelConsumption;
    @JsonIgnore
    @ApiModelProperty(value = "数据总条数", hidden = true)
    private Integer total;

    public FleetCarCountAndCarInfoListVO() {
        this.carStatus = new FleetCarStatusDto();
        carStatus.setDuration(0L);
        carStatus.setSpeed(0);
        carStatus.setOil(0D);
        carStatus.setTodayMileages(0);
    }
}
