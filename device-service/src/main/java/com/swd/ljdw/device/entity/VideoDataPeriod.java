package com.swd.ljdw.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 免费流量周期表
 * @TableName t_video_data_period
 */
@TableName(value ="t_video_data_period")
@Data
public class VideoDataPeriod implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备id
     */
    @TableField(value = "car_id")
    private Long carId;

    /**
     * 视频Pro版免费流量（B）
     */
    @TableField(value = "free_data_size")
    private Long freeDataSize;

    /**
     * 周期开始时间
     */
    @TableField(value = "start_time")
    private Date startTime;

    /**
     * 周期结束时间
     */
    @TableField(value = "end_time")
    private Date endTime;

    /**
     * 开始时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 结束时间
     */
    @TableField(value = "update_time")
    private Date updateTime;
}