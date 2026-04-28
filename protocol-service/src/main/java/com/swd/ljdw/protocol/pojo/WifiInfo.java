package com.swd.ljdw.protocol.pojo;

import lombok.Data;

import java.util.Objects;

@Data
public class WifiInfo {
    /** 无效MAC地址 */
    public static final String INVALID_MAC = "00:00:00:00:00:00";
    /**
     * MAC地址
     */
    private String mac;

    /**
     * MAC地址原始数据
     */
    private byte[] orgMac;
    /**
     * 信号强度
     */
    private Integer signal;

    /**
     * 居家状态
     */
    private Integer homeStatus;

    public Integer getHomeStatus() {
        return homeStatus;
    }

    public void setHomeStatus(Integer homeStatus) {
        this.homeStatus = homeStatus;
    }

    public static boolean isValid(WifiInfo wifiInfo) {
        return Objects.nonNull(wifiInfo)
                && !Objects.equals(wifiInfo.getMac(), INVALID_MAC);
    }
}
