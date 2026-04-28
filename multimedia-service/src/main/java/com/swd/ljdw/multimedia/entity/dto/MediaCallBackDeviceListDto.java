package com.swd.ljdw.multimedia.entity.dto;


import lombok.Data;

@Data
public class MediaCallBackDeviceListDto {


    /**
     * 终端SIM唯一标识的ID
     */
    private String deviceId;

    /**
     * 与deviceId唯一标识一个设备的一条流
     */
    private Integer channelId;

    /**
     * 0 实时流， 1 历史流，2 对讲，3监听
     */
    private Integer tag;

    /**
     * 0 推流到了， 1 超时， 2 异常断流 3 无人观看（未在规定时间观看）4 设备主动断连 5 视频设备流量上报
     */
    private Integer status;

    /**
     * 播放消耗的字节数（outbound）
     */
    private Long flowDataSize;

    /**
     * 开始播放时间（毫秒级时间戳）
     */
    private Long startTime;

    /**
     * 结束播放时间（毫秒级时间戳）
     */
    private Long endTime;

}
