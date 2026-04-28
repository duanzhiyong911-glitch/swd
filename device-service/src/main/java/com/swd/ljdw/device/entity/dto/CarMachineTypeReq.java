package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 车辆-设备类型-修改
 *
 * @author: saiuna
 * @Date: 2020/12/24  14:08
 */
@Data
public class CarMachineTypeReq extends UserReq {

    @ApiModelProperty(value = "imei数组")
    private List<String> imeis;

    /**
     * 新类型
     */
    @ApiModelProperty(value = "新类型")
    private Integer newMachineTypeId;
}
