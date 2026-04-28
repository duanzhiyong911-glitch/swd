package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

import java.util.Objects;
/**
 * @author admin
 */
@Data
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


    public static boolean isValid(WifiInfo wifiInfo) {
        return Objects.nonNull(wifiInfo)
                && !Objects.equals(wifiInfo.getMac(), INVALID_MAC);
    }
}
