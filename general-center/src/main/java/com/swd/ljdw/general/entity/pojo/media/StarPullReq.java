package com.swd.ljdw.general.entity.pojo.media;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
@ApiModel(description = "下发实时、回放信令视频请求")
public class StarPullReq {

    @ApiModelProperty(value = "设备id", required = true)
    private String deviceId;

    @ApiModelProperty(value = "密钥", required = true)
    private String key;

    @ApiModelProperty(value = "通道号", required = true)
    private Integer channelNumber;

    @ApiModelProperty(value = "tag 0表示实时音视频, 1表示历史回放的流,2表示双向对讲，3标识监听", required = true)
    private Integer tag;

    @ApiModelProperty(value = "经度")
    private String longitude;

    @ApiModelProperty(value = "纬度")
    private String latitude;

    @ApiModelProperty(value = "开始时间,回放请求时传入 yyyy-MM-dd HH:mm:ss")
    private String startTime;

    @ApiModelProperty(value = "结束时间，回放请求时传入 yyyy-MM-dd HH:mm:ss")
    private String endTime;

    @ApiModelProperty(value = "平台 0. web端(默认) 1. 安卓 2.苹果 3. 微信小程序 4. PC")
    private Integer platform;

}
