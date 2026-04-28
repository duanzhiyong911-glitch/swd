package com.swd.ljdw.location.entity.dto.comsumer.wayz;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WayzReq {
    /**
     * 定位数据收集的时间戳（UTC 时间，单位：毫秒
     */
    private Long timestamp;
    /**
     * 随机生成定位请求的 UUI
     */
    private String id;
    /**
     * 设备相关信息
     */
    private Asset asset;
    /**
     * 定位请求数据
     */
    private Location location;
}
