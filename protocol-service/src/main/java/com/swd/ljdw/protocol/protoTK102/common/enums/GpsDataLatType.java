package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/24
 */
public enum GpsDataLatType {
    /**
     * 北纬
     */
    NORTH("N", "北纬"),
    /**
     * 南纬
     */
    SOUTH("S", "南纬");

    /**
     * 标识
     */
    private final String flag;
    /**
     * 描述
     */
    private final String desc;

    GpsDataLatType(String flag, String desc) {
        this.flag = flag;
        this.desc = desc;
    }

    public static GpsDataLatType get(String flag) {
        for (GpsDataLatType value : GpsDataLatType.values()) {
            if (Objects.equals(value.flag, flag)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无效的南北纬标识" + flag);
    }

    public static boolean isNorth(String flag) {
        return get(flag) == NORTH;
    }
}
