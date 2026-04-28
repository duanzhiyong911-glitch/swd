package com.swd.ljdw.api.pojo.device;

import lombok.Data;

/**
 * 视频设备流量明细
 *
 * @author lrk
 */
@Data
public class RemoteVideoDataDetailDto {

    /**
     * 流量明细id
     */
    private String detailId;

    /**
     * 设备id
     */
    private Long carId;

    /**
     * IMEI
     */
    private String imei;

    /**
     * 明细类型，1:充值 2:回收 3:消耗
     */
    private Integer detailType;

    /**
     * 批次ID，充值/回收时不为 NULL
     */
    private Long batchId;

    /**
     * 标准版流量大小（B）
     */
    private Long standardDataSize;

    /**
     * Pro版流量大小（B）
     */
    private Long proDataSize;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 明细时间
     */
    private String detailTime;

    /**
     * 通道号
     */
    private Integer channelNumber;

    /**
     * 播放开始时间
     */
    private String startPlayTime;

    /**
     * 播放结束时间
     */
    private String endPlayTime;

    /**
     * 播放时长(单位: 毫秒)
     */
    private Long duration;

    /**
     * 创建时间
     */
    private String createTime;

}