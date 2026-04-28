package com.swd.ljdw.api.pojo.multimedia.openapi;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class RemoteMediaPlayBackStartPullReqVO extends RemoteMediaStartPushReqVO {

    /**开始时间 */
    @ApiModelProperty(value = "开始时间,回放请求时传入 yyyy-MM-dd HH:mm:ss")
    private String startTime;

    /**结束时间 */
    @ApiModelProperty(value = "结束时间，回放请求时传入 yyyy-MM-dd HH:mm:ss")
    private String endTime;

    /**
     * 0. web端 1. 安卓 2.苹果 3. 微信小程序 4. PC
     * 不同平台可能下行流媒体协议不一致，先扩展一下这里
     */
    @ApiModelProperty(value = "0. web端 1. 安卓 2.苹果 3. 微信小程序 4. PC",required = true)
    private Integer platform;

    @ApiModelProperty(value = "时区，单位：秒")
    private Integer timeZoneSecond;

}
