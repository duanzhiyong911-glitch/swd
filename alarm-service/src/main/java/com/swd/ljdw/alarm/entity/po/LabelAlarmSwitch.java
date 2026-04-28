package com.swd.ljdw.alarm.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 子标签报警开关
 * @TableName label_alarm_switch
 */
@TableName(value ="label_alarm_switch")
@Data
public class LabelAlarmSwitch implements Serializable {
    /**
     * 标签表主键id
     */
    @ApiModelProperty("标签表主键id")
    @TableField(value = "label_id")
    private Long labelId;

    /**
     * 报警类型（1，高温；2，低温；3，湿度）
     */
    @ApiModelProperty("报警类型（1，高温；2，低温；3，湿度）")
    @TableField(value = "type")
    private Integer type;

    /**
     * 是否打开高温报警（0，关闭；1，打开）
     */
    @ApiModelProperty("是否打开高温报警（0，关闭；1，打开）")
    @TableField(value = "is_open")
    private Integer isOpen;

    /**
     * 报警阈值
     */
    @ApiModelProperty("报警阈值")
    @TableField(value = "value")
    private Integer value;
    
    /**
     * 缓冲时长（s）
     */
    @ApiModelProperty("缓冲时间")
    @TableField(value = "duration")
    private Long duration;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}