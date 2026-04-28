package com.swd.ljdw.protocol.protoQG.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/24
 */
public enum GpsDataLonType {
    /**
     * 东经
     */
    EAST(1,"E", "东经"),
    /**
     * 西经
     */
    WEST(0,"W", "西经");

    /**
     * 标识
     */
    private final Integer flag;
    /**
     * 值
     */
    private final String value;
    /**
     * 描述
     */
    private final String desc;

    GpsDataLonType(Integer flag,String value, String desc) {
        this.flag = flag;
        this.value = value;
        this.desc = desc;
    }

    public static GpsDataLonType get(Integer flag) {
        for (GpsDataLonType value : GpsDataLonType.values()) {
            if (Objects.equals(value.flag, flag)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无效的东西经标识" + flag);
    }

    public static GpsDataLonType get(String value) {
        for (GpsDataLonType type : GpsDataLonType.values()) {
            if (Objects.equals(type.value, value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("无效的东西经标识" + value);
    }

    public static boolean isEast(Integer flag) {
        return get(flag) == EAST;
    }

    public static boolean isEast(String value) {
        return get(value) == EAST;
    }
}
