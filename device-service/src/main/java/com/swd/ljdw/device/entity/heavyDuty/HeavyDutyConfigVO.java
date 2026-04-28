package com.swd.ljdw.device.entity.heavyDuty;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeavyDutyConfigVO {
    @ApiModelProperty(value = "电压（mV）")
    private BigDecimal hdVoltageOne;

    @ApiModelProperty(value = "载重（t）")
    private BigDecimal heavyDutyOne;

    @ApiModelProperty(value = "电压（mV）")
    private BigDecimal hdVoltageTwo;

    @ApiModelProperty(value = "载重（t）")
    private BigDecimal heavyDutyTwo;

    @ApiModelProperty(value = "数据传输类型")
    private Integer dataTransmissionType;

    @ApiModelProperty(value = "蓝牙模块MAC地址")
    private String mac;

    @ApiModelProperty(value = "蓝牙模块是否低电量")
    private Boolean isLowPower;

    @ApiModelProperty(value = "蓝牙配对状态，1：配对中，2：配对成功，3配对失败")
    private Integer bluetoothStatus;

    @ApiModelProperty(value = "指令流水号")
    private String serNO;

    @ApiModelProperty(value = "指令状态，0：发送失败 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答")
    private Integer remoteControlState;
}
