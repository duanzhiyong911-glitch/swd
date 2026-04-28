package com.swd.ljdw.device.entity.heavyDuty;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class HeavyDutyConfigReq {
    @ApiModelProperty(value = "电压（mV）")
    @NotNull(message = "标定电压不能为空")
    private BigDecimal hdVoltageOne;
    @ApiModelProperty(value = "载重（t）")
    @NotNull(message = "标定载重不能为空")
    private BigDecimal heavyDutyOne;
    @ApiModelProperty(value = "电压（mV）")
    @NotNull(message = "标定电压不能为空")
    private BigDecimal hdVoltageTwo;
    @ApiModelProperty(value = "载重（t）")
    @NotNull(message = "标定载重不能为空")
    private BigDecimal heavyDutyTwo;
    @ApiModelProperty(value = "车辆ID")
    @NotNull(message = "设备id不能为空")
    private Long carId;

    @NotNull
    @ApiModelProperty(value = "数据传输类型")
    private Integer dataTransmissionType;

    @ApiModelProperty(value = "蓝牙模块MAC地址")
    private String mac;

    @ApiModelProperty(value = "指令流水号")
    private String serNO;
}
