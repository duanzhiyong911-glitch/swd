package com.swd.ljdw.device.entity.pojo.rollCall;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-点名车辆信息入参")
public class RollCallCarsDto {

    @ApiModelProperty("目标组织id")
    private String targetEntId;
    @ApiModelProperty("车辆分组id")
    private List<Long> carGroupIds;
    @ApiModelProperty("地图类型")
    private Integer mapType;
    @ApiModelProperty("搜索设备名或者imei")
    private String name;

}
