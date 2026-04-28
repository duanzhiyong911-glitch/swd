package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 子标签报警开关
 * @TableName label_alarm_switch
 */
@Data
public class LabelAlarmSwitchDto implements Serializable {
    /**
     * 标签表主键id
     */
    @ApiModelProperty("标签表主键id")
    private Long labelId;

    /**
     * 报警类型（1，高温；2，低温；3，湿度）
     */
    @ApiModelProperty("报警类型（1，高温；2，低温；3，湿度）")
    private Integer type;

    /**
     * 是否打开高温报警（0，关闭；1，打开）
     */
    @ApiModelProperty("是否打开高温报警（0，关闭；1，打开）")
    private Integer isOpen;

    /**
     * 报警阈值
     */
    @ApiModelProperty("报警阈值")
    private Integer value;
    
    /**
     * 缓冲时长（s）
     */
    @ApiModelProperty("缓冲时间")
    private Long duration;

}