package com.swd.ljdw.location.entity.dto.label;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 标签温湿度历史记录
 * @TableName label_point_history
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LabelPointHistoryDto implements Serializable {
    /**
     * 子标签id
     */
    private String tagId;

    /**
     * 点位时间
     */
    private String pointDt;

    /**
     * 温度
     */
    private Integer temperature;

    /**
     * 温度1
     */
    private Integer temperature1;

    /**
     * 温度2
     */
    private Integer temperature2;

    /**
     * 温度3
     */
    private Integer temperature3;
    
    /**
     * 湿度百分比
     */
    private Integer humidity;
    
    /**
     * 电量百分比
     */
    private Integer power;
    
    /**
     * 纬度
     */
    private Double lat;

    /**
     * 经度
     */
    private Double lon;
    
    /** 上个点 */
    private String prePoint;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}