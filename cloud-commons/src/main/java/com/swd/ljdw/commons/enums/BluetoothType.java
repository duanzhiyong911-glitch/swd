package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.BooleanUtils;

import java.util.Arrays;
import java.util.Objects;

/**
 * 蓝牙模块类型，枚举值与协议命令参数保持一致
 *
 * @author lrk
 * @date 2025/11/20
 */
@Getter
@AllArgsConstructor
public enum BluetoothType {

    DOOR_CONTACT(1, "门磁", true),
    TIRE_PRESSURE(2, "胎压", false),
    TEMPERATURE(3, "温度", false),
    BEACON_POSITIONING(4, "信标定位", false),
    OIL_ROD(5, "油杆", false),
    LOAD_CAPACITY(6, "载重", false),
    ;

    private Integer type;
    private String desc;
    private boolean isSupport;


    public static BluetoothType getByType(Integer type) {
        return Arrays.stream(BluetoothType.values())
                .filter(item -> item.getType().equals(type))
                .findFirst()
                .orElse(null);
    }

    public static boolean isSupport(Integer type) {
        BluetoothType bluetoothType = getByType(type);
        if (Objects.isNull(bluetoothType)) {
            return false;
        }
        return BooleanUtils.isTrue(bluetoothType.isSupport);
    }

}
