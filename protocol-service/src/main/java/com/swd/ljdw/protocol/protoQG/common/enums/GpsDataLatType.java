package com.swd.ljdw.protocol.protoQG.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/24
 */
public enum GpsDataLatType {
    /**
     * 北纬
     */
    NORTH(0,"N", "北纬"),
    /**
     * 南纬
     */
    SOUTH(1, "S", "南纬");

    /** 标识 */
    private final Integer flag;
    /** 值 */
    private final String value;
    /** 描述 */
    private final String desc;

    GpsDataLatType(Integer flag, String value, String desc) {
        this.flag = flag;
        this.value = value;
        this.desc = desc;
    }

    public static GpsDataLatType get(Integer flag) {
        for (GpsDataLatType value : GpsDataLatType.values()) {
            if (Objects.equals(value.flag, flag)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无效的南北纬标识" + flag);
    }

    public static GpsDataLatType get(String flag) {
        for (GpsDataLatType value : GpsDataLatType.values()) {
            if (Objects.equals(value.value, flag)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无效的南北纬标识" + flag);
    }

    public static boolean isNorth(Integer flag) {
        return get(flag) == NORTH;
    }

    public static boolean isNorth(String flag) {
        return get(flag) == NORTH;
    }
}
