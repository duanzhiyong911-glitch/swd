package com.swd.ljdw.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 视频设备流量日统计表
 * @TableName t_video_data_day_stat
 */
@TableName(value ="t_video_data_day_stat")
@Data
public class VideoDataDayStat implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 日期
     */
    @TableField(value = "stat_date")
    private String statDate;

    /**
     * 设备id
     */
    @TableField(value = "car_id")
    private Long carId;

    /**
     * 明细类型，1:充值 2:回收 3:消耗
     */
    @TableField(value = "detail_type")
    private Integer detailType;

    /**
     * 标准版流量（B）
     */
    @TableField(value = "standard_data_size")
    private Long standardDataSize;

    /**
     * Pro版流量（B）
     */
    @TableField(value = "pro_data_size")
    private Long proDataSize;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private String createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private String updateTime;

}