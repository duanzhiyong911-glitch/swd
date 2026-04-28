package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 播放器拿地址请求类
 * @author admin
 */
@Data
public class MediaPlayBackStartPullReqVO extends MediaStartPushReqVO {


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

    @ApiModelProperty(value = "是否切换播放器：1.是 0.否,目前仅作用在web端")
    private Integer switchPlayer;



}
