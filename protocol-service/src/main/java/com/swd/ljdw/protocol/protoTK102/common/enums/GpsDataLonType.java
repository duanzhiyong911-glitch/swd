package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/24
 */
public enum GpsDataLonType {
    /**
     * 东经
     */
    EAST("E", "东经"),
    /**
     * 西经
     */
    WEST("W", "西经");

    /**
     * 标识
     */
    private final String flag;
    /**
     * 描述
     */
    private final String desc;

    GpsDataLonType(String flag, String desc) {
        this.flag = flag;
        this.desc = desc;
    }

    public static GpsDataLonType get(String flag) {
        for (GpsDataLonType value : GpsDataLonType.values()) {
            if (Objects.equals(value.flag, flag)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无效的东西经标识" + flag);
    }

    public static boolean isEast(String flag) {
        return get(flag) == EAST;
    }
}
