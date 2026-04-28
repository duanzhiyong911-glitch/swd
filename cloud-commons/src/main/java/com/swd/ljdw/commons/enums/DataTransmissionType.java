package com.swd.ljdw.commons.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * 数据传输方式
 *
 * @author lrk
 * @date 2025/8/29
 */
@Getter
public enum DataTransmissionType {

    WIRED(1, "有线"),
    BLUETOOTH(2, "蓝牙");

    private Integer type;
    private String desc;

    DataTransmissionType(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static boolean isBluetooth(Integer type) {
        return Objects.equals(type, DataTransmissionType.BLUETOOTH.getType());
    }

}
