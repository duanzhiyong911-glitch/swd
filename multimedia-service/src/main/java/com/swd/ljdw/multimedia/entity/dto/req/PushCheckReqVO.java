package com.swd.ljdw.multimedia.entity.dto.req;

import lombok.Data;

@Data
public class PushCheckReqVO {


    /**
     * 唯一标识
     */
    private String traceId;

    /**
     * 终端SIM唯一标识的ID
     */
    private String deviceId;

    /**
     * 与deviceId唯一标识一个设备的一条流
     */
    private Integer channelId;

    /**
     * 0表示实时音视频，1表示录制的音视频
     */
    private Integer tag;

    /**
     * 0:停止超时检测,1恢复超时检测
     */
    private Integer enable;


}
