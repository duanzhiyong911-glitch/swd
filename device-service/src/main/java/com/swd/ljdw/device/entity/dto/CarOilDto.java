package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 油量
 *
 * @author Leon
 * 2019年1月9日 下午9:22:11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarOilDto {
    /**
     * 车辆id
     */
    @ApiModelProperty(value = "车辆id")
    private Long carId;
    /**
     * 满箱油量
     */
    @ApiModelProperty(value = "满箱油量")
    private Integer fullCapacity;
    /**
     * 最大电阻
     */
    @ApiModelProperty(value = "最大电阻")
    private Integer maxResistance;
    /**
     * 最小电阻
     */
    @ApiModelProperty(value = "最小电阻")
    private Integer minResistance;

    /**
     * 空箱标准
     */
    @ApiModelProperty(value = "空箱标准")
    private Integer emptyRule;
    /**
     * 油量报警变化值L
     */
    @ApiModelProperty(value = "油量报警变化值L")
    private Integer oilAlarmCapacity;
    /**
     * 油箱等级
     */
    @ApiModelProperty(value = "油箱等级")
    private Integer oilTankGrade;

    /**
     * 油量报警指令值,欧姆
     */
    @ApiModelProperty(value = "油量报警指令值,欧姆")
    private Integer configOilChange;
    /**
     * 油箱形状
     */
    @ApiModelProperty(value = "油箱形状")
    private Integer oilShape;
    /**
     * 主油箱探测方式：0：电容式（默认）；1：超声波式
     */
    @ApiModelProperty(value = "主油箱探测方式：0：电容式（默认）；1：超声波式")
    private Integer detectMethod;
    /**
     * 扩展字段
     */
    @ApiModelProperty(value = "扩展字段")
    private String exData;

    @ApiModelProperty(value = "数据传输类型，1：有线传输，2：蓝牙传输")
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
