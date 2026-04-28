package com.swd.ljdw.alarm.entity.po;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.swd.ljdw.alarm.config.DateToStringSerializer;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * 偷油记录表
 * @TableName t_steel_intervals
 */
@TableName(value ="t_steal_intervals")
@Data
@Builder
public class StealIntervals implements Serializable {
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 设备imei号
     */
    @TableField(value = "imei")
    private String imei;
    
    /**
     * 邮箱号码：0 总油箱，1 主油箱，2 副油箱1号
     */
    @TableField(value = "oil_num")
    private Integer oilNum;
    
    /**
     * 油量变化总量
     */
    @TableField(value = "volume")
    private Double volume;
    
    /**
     * UTC0 偷油开始时间（"yyyy-MM-dd HH-mm-ss"）
     */
    @TableField(value = "start_time")
    @JSONField(serializeUsing = DateToStringSerializer.class)
    private String startTime;
    
    /**
     * UTC0 偷油结束时间（"yyyy-MM-dd HH-mm-ss"）
     */
    @TableField(value = "end_time")
    @JSONField(serializeUsing = DateToStringSerializer.class)
    private String endTime;
    
    /**
     * 油量变化总时长（s）
     */
    @TableField(value = "total_refuel_times")
    private Long totalRefuelTimes;
    
    /**
     * 初始油量
     */
    @TableField(value = "start_oil")
    private Double startOil;
    
    /**
     * 结束油量
     */
    @TableField(value = "end_oil")
    private Double endOil;
    
    /**
     * 原始经度
     */
    @TableField(value = "lon")
    private Double lon;
    
    /**
     * 原始纬度
     */
    @TableField(value = "lat")
    private Double lat;
    
    /**
     * 结束经度
     */
    @TableField(value = "end_lon")
    private Double endLon;
    
    /**
     * 结束纬度
     */
    @TableField(value = "end_lat")
    private Double endLat;
    
    /**
     * 油量状态：1 加油，2 偷油
     */
    @TableField(value = "status")
    private Integer status;
    
    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JSONField(serializeUsing = DateToStringSerializer.class)
    private String createTime;
    
    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    @JSONField(serializeUsing = DateToStringSerializer.class)
    private String updateTime;
    
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
