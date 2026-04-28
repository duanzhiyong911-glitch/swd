package com.swd.ljdw.protocol.pojo;

import lombok.Data;

@Data
public class VideoInfo {

    /**
     * 通道号
     */
    private Integer channelNumber;

    /**
     * 码流类型
     */
    private Integer steamType;


    private String videoIp;

    private Integer videoPort;

    /**
     * 数据类型，0实时音视频，1回放音视频，2双向对讲，3监听
     */
    private Integer tag;

    /**
     * 回放控制类型：0.开始回放，1.暂停回放，2.结束回放，3.快进回放，4.关键帧快退回放，5.拖动回放，6.关键帧播放
     */
    private Integer controlType;

    /**
     * 快进或快退倍速：0.无效，1.1倍，2.2倍，3.4倍，4.8倍，5.16倍
     */
    private Integer fastForwardOrRewindMultiplier;

}
