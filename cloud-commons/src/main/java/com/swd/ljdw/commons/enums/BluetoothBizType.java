package com.swd.ljdw.commons.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 蓝牙模块业务类型
 *
 * @author lrk
 * @date 2025/8/29
 */
@Getter
public enum BluetoothBizType {

    HEAVY_DUTY(1, "载重，载重1"),
    MAIN_FUEL_TANK(2, "主油箱，油箱1"),
    AUXILIARY_FUEL_TANK(3, "副油箱，油箱2"),
    DOOR_CONTACT_1(4, "门磁，门磁1"),
    DOOR_CONTACT_2(5, "门磁，门磁2"),
    ;

    private Integer type;
    private String desc;

    BluetoothBizType(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static boolean isV1BizType(Integer bizType) {
        // v1版本，last_pos跟mac，而不是业务类型
        return HEAVY_DUTY.getType().equals(bizType) || MAIN_FUEL_TANK.getType().equals(bizType) || AUXILIARY_FUEL_TANK.getType().equals(bizType);
    }

    public static BluetoothBizType getByType(Integer type) {
        return Arrays.stream(BluetoothBizType.values())
                .filter(item -> item.getType().equals(type))
                .findFirst()
                .orElse(null);
    }

    /**
     * 视产品设计决定是否需要抹掉mac
     */
    public static boolean needWipeMac(Integer type) {
        return Objects.equals(DOOR_CONTACT_1.getType(), type) || Objects.equals(DOOR_CONTACT_2.getType(), type);
    }

}
