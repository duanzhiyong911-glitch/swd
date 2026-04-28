package com.swd.ljdw.multimedia.entity.dto.res;

import lombok.Data;


/**
 *
 */
@Data
public class MediaStartPushResVO extends MediaBaseResVO{


    /**
     * 推流Ip地址
     */
    private String serverIp;

    /**
     * 推流tcp端口号
     */
    private Integer tcpPort;

    /**
     * 推流UDP端口号
     */
    private Integer udpPort;

    /**
     * 应答消息
     */
    private String msg;

    /**
     * rtmp地址端口
     */
    private Integer pull_rtmpport;

    /**
     * ws端口
     */
    private Integer pull_wsport;

    /**
     * wss端口
     */
    private Integer pull_wssport;

    /**
     * 域名
     */
    private String domain;

    /**
     * 域名端口
     */
    private Integer domainPort;

    /**
     * 地区
     */
    private String region;

}
