package com.swd.ljdw.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 视频设备流量月统计表
 */
@TableName(value ="t_video_data_month_stat")
@Data
public class VideoDataMonthStat implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备id
     */
    @TableField(value = "car_id")
    private Long carId;

    /**
     * 标准版已用免费流量（B）
     */
    @TableField(value = "standard_free_used_size")
    private Long standardFreeUsedSize;

    /**
     * Pro版已用免费流量（B）
     */
    @TableField(value = "pro_free_used_size")
    private Long proFreeUsedSize;

    /**
     * Pro版用超流量（B）
     */
    @TableField(value = "pro_overuse_size")
    private Long proOveruseSize;

    /**
     * 已用付费流量（B）
     */
    @TableField(value = "paid_used_size")
    private Long paidUsedSize;

    /**
     * 当月付费流量总量（B）
     */
    @TableField(value = "paid_total_size")
    private Long paidTotalSize;

    /**
     * 上月剩余付费流量（B）
     */
    @TableField(value = "paid_rollover_size")
    private Long paidRolloverSize;

    /**
     * 月份
     */
    @TableField(value = "stat_month")
    private String statMonth;

    /**
     * 使用情况，1:正常 2:流量预警 3:流量耗尽
     */
    @TableField(value = "data_status")
    private Integer dataStatus;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

}