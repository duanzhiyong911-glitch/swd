package com.swd.ljdw.location.entity.dto.comsumer.wayz;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WayZWifi {
    /**
     * 必填 设备网卡的 MAC 地址
     */
    private String macAddress;

    /**
     * 必填 信号强度，单位为：-dBm，即取真实信号强度的绝对值
     */
    private Integer signalStrength;

    /**
     * WiFi 的 ssid 名称，注意：JSON 编码时需要进行转义编码
     */
    private String ssid;

    /**
     * 指定通道下的频率，单位： MHz
     */
    private Integer frequency;
    /**
     * WiFi 子频段的通道编号
     */
    private Integer channel;
    /**
     * 设备是否已连接在该 AP 下，如果是"False"则可以省略此字段
     */
    private Boolean connected;

}
