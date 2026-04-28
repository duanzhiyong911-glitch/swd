package com.swd.ljdw.location.entity.dto.position;

/**
 * @author LSY
 * @since 2021/12/13
 */
public class BluetoothInfo {
    /**
     * MAC地址
     */
    private String mac;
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

    public Integer getSignal() {
        return signal;
    }

    public void setSignal(Integer signal) {
        this.signal = signal;
    }
}
