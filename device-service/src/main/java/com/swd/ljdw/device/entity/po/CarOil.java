package com.swd.ljdw.device.entity.po;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 油量
 *
 * @author Leon
 * 2019年1月9日 下午9:22:11
 */
@Data
public class CarOil {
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
     * 油箱形状
     */
    @ApiModelProperty(value = "油箱形状")
    private Integer oilShape;
    /**
     * 主油箱探测方式：0：电容式（默认）；1：超声波式
     */
    @ApiModelProperty(value = "主油箱探测方式：0：电容式（默认）；1：超声波式")
    private Integer detectMethod;
}
