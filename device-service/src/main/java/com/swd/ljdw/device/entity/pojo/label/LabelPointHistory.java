package com.swd.ljdw.device.entity.pojo.label;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 标签温湿度历史记录
 * @TableName label_point_history
 */
@TableName(value ="label_point_history")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LabelPointHistory implements Serializable {
    /**
     * 子标签id
     */
    @ApiModelProperty("子标签id")
    @TableField(value = "tag_id")
    private String tagId;

    /**
     * 点位时间
     */
    @ApiModelProperty("点位时间")
    @TableField(value = "pointDt")
    private String pointDt;

    /**
     * 温度
     */
    @ApiModelProperty("温度")
    @TableField(value = "temperature")
    private Integer temperature;

    /**
     * 温度1
     */
    @ApiModelProperty("温度1")
    @TableField(value = "temperature_1")
    private Integer temperature1;

    /**
     * 温度2
     */
    @ApiModelProperty("温度2")
    @TableField(value = "temperature_2")
    private Integer temperature2;

    /**
     * 温度3
     */
    @ApiModelProperty("温度3")
    @TableField(value = "temperature_3")
    private Integer temperature3;

    /**
     * 湿度百分比
     */
    @ApiModelProperty("湿度")
    @TableField(value = "humidity")
    private Integer humidity;
    
    /**
     * 电量百分比
     */
    @ApiModelProperty("电量")
    @TableField(value = "power")
    private Integer power;

    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    @TableField(value = "lat")
    private Double lat;

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    @TableField(value = "lon")
    private Double lon;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}