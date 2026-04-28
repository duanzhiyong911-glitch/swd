package com.swd.ljdw.multimedia.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lrk
 */
@Data
public class PullUrlBatchRes {

    @ApiModelProperty("播放地址")
    private String rtmpUrl;

    @ApiModelProperty("播放地址")
    private String webUrl;

    @ApiModelProperty("播放地址")
    private String webrtcUrl;

    @ApiModelProperty("播放地址")
    private String webFlvUrl;

    @ApiModelProperty("app使用webRtc播放地址")
    private String appPushWebRtc;

    /**
     * 下发回放控制标志 true:下发回放控制 false:不下发回放控制
     */
    private Boolean controlFlag;

    @ApiModelProperty("设备号")
    private String imei;

    @ApiModelProperty("通道号")
    private Integer channelNumber;

    @ApiModelProperty(value = "code码")
    private String code;

    @ApiModelProperty(value = "错误消息")
    private String msg;
}
