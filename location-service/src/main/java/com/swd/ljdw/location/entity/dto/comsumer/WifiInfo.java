package com.swd.ljdw.location.entity.dto.comsumer;

import java.util.Objects;

public class WifiInfo {
    /** 无效MAC地址 */
    public static final String INVALID_MAC = "00:00:00:00:00:00";

    /** MAC地址 */
    private String mac;

    /**
     * MAC地址原始数据
     */
    private byte[] orgMac;
    /**
     * 信号强度
     */
    private Integer signal;

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public byte[] getOrgMac() {
        return orgMac;
    }

    public void setOrgMac(byte[] orgMac) {
        this.orgMac = orgMac;
    }

    public Integer getSignal() {
        return signal;
    }

    public void setSignal(Integer signal) {
        this.signal = signal;
    }

    public static boolean isValid(WifiInfo wifiInfo) {
        return Objects.nonNull(wifiInfo)
                && !Objects.equals(wifiInfo.getMac(), INVALID_MAC);
    }
}
