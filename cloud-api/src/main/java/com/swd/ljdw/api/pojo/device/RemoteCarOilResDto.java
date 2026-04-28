package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zcone
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarOilResDto {

    /** 车辆id */
    @ApiModelProperty(value = "车辆id")
    private Long carId;
    /** 满箱油量 */
    @ApiModelProperty(value = "满箱油量")
    private Integer fullCapacity;
    /** 最大电阻 */
    @ApiModelProperty(value = "最大电阻")
    private Integer maxResistance;
    /** 最小电阻 */
    @ApiModelProperty(value = "最小电阻")
    private Integer minResistance;
    /** 空箱标准 */
    @ApiModelProperty(value = "空箱标准")
    private Integer emptyRule;
    /** 油箱等级 */
    @ApiModelProperty(value = "油箱等级")
    private Integer oilTankGrade;
    /** 油量报警变化值L */
    @ApiModelProperty(value = "油量报警变化值L")
    private Integer oilAlarmCapacity;
    /** 油量报警指令值,欧姆*/
    @ApiModelProperty(value = "油量报警指令值,欧姆")
    private Integer configOilChange;
    /**油箱形状*/
    @ApiModelProperty(value = "油箱形状")
    private Integer oilShape;
    /**主油箱探测方式：0：电容式（默认）；1：超声波式 */
    @ApiModelProperty(value = "主油箱探测方式：0：电容式（默认）；1：超声波式")
    private Integer detectMethod;
    /**扩展字段*/
    @ApiModelProperty(value = "扩展字段")
    private String exData;

}
