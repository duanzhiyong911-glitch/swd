package com.swd.ljdw.multimedia.entity.dto.res;

import lombok.Data;

@Data
public class MediaStartPullResVO extends MediaBaseResVO{


    /**
     * 播放服务ip地址
     */
    private String serverIp;

    /**
     * 播放服务端口号
     */
    private String port;

    /**
     * 播放地址
     */
    private String url;

    /**
     * 域名
     */
    private String domain;

    /**
     * 域名端口
     */
    private String domainPort;

    /**
     * 地区
     */
    private String region;

}
