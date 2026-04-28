package com.swd.ljdw.api.pojo.multimedia.openapi;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class RemoteVideoInfo {

    /**
     * 通道号
     */
    @ApiModelProperty(value = "通道号,监听V6、V6-S传通道2",required = true)
    private Integer channelNumber;

    /**
     * 码流类型
     */
    @ApiModelProperty(value = "码流类型：实时/监听/对讲：0主码流，1子码流 回放：1 主码流 2 子码流。实时需要传子码流，回放需要传主码流，监听和双向对讲传子码流",required = true)
    private Integer steamType;


    /**
     * 推流IP
     */
    @ApiModelProperty(hidden = true)
    private String videoIp;

    /**
     * 推流端口
     */
    @ApiModelProperty(hidden = true)
    private String videoPort;


    /**
     * 数据类型
     */
    @ApiModelProperty(value = "0表示实时音视频, 1表示历史回放的流,2表示双向对讲，3标识监听",required = true)
    private Integer tag;


    /**
     * 回放控制类型
     */
    @ApiModelProperty(value = "控制类型：0.开始回放，1.暂停回放，2.结束回放，3.快进回放，4.关键帧快退回放，5.拖动回放，6.关键帧播放")
    private Integer controlType;

    /**
     * 快进或快退倍速
     */
    @ApiModelProperty(value = "快进或快退倍速：0.无效，1.1倍，2.2倍，3.4倍，4.8倍，5.16倍")
    private Integer fastForwardOrRewindMultiplier;

}
