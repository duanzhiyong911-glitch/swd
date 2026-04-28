package com.swd.ljdw.device.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 视频设备流量明细表
 * @TableName t_video_data_detail
 */
@TableName(value ="t_video_data_detail")
@Data
public class VideoDataDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 流量明细id
     */
    @TableId(value = "detail_id")
    private String detailId;

    /**
     * 设备id
     */
    @TableField(value = "car_id")
    private Long carId;

    /**
     * IMEI
     */
    @TableField(value = "imei")
    private String imei;

    /**
     * 明细类型，1:充值 2:回收 3:消耗
     */
    @TableField(value = "detail_type")
    private Integer detailType;

    /**
     * 批次ID，充值/回收时不为 NULL
     */
    @TableField(value = "batch_id")
    private Long batchId;

    /**
     * 标准版流量大小（B）
     */
    @TableField(value = "standard_data_size")
    private Long standardDataSize;

    /**
     * Pro版流量大小（B）
     */
    @TableField(value = "pro_data_size")
    private Long proDataSize;

    /**
     * 操作人
     */
    @TableField(value = "operator")
    private String operator;

    /**
     * 明细时间
     */
    @TableField(value = "detail_time")
    private String detailTime;

    /**
     * 通道号
     */
    @TableField(value = "channel_number")
    private Integer channelNumber;

    /**
     * 播放开始时间
     */
    @TableField(value = "start_play_time")
    private String startPlayTime;

    /**
     * 播放结束时间
     */
    @TableField(value = "end_play_time")
    private String endPlayTime;

    /**
     * 播放时长(单位: 毫秒)
     */
    @TableField(value = "duration")
    private Long duration;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private String createTime;

}