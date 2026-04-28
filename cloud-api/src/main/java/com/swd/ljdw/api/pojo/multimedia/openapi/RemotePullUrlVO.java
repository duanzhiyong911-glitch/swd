package com.swd.ljdw.api.pojo.multimedia.openapi;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class RemotePullUrlVO {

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

}
