package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author lrk
 */
@Data
public class CarOilBluetoothConfigReq {

    @NotNull(message = "设备ID不能为空")
    @ApiModelProperty(value = "设备id")
    private Long carId;

    @NotNull(message = "油箱等级不能为空")
    @ApiModelProperty(value = "油箱等级")
    private Integer oilTankGrade;

    @NotBlank(message = "MAC地址不能为空")
    @ApiModelProperty(value = "蓝牙模块MAC地址")
    private String mac;

    @ApiModelProperty(value = "指令流水号")
    private String serNO;

}
