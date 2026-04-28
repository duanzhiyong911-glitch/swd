package com.swd.ljdw.device.entity.heavyDuty;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author lrk
 */
@Data
public class HeavyDutyBluetoothConfigReq {

    @NotNull(message = "设备id不能为空")
    @ApiModelProperty(value = "车辆ID")
    private Long carId;

    @NotBlank(message = "mac不能为空")
    @ApiModelProperty(value = "蓝牙模块MAC地址")
    private String mac;

    @ApiModelProperty(value = "指令流水号")
    private String serNO;
}
