package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/24
 */
public enum GpsDataValidType {
    /**
     * 无效
     */
    INVALID("V", "无效"),
    /**
     * 有效
     */
    VALID("A", "有效");

    /**
     * 标识
     */
    private final String flag;
    /**
     * 描述
     */
    private final String desc;

    GpsDataValidType(String flag, String desc) {
        this.flag = flag;
        this.desc = desc;
    }

    public static GpsDataValidType get(String flag) {
        for (GpsDataValidType value : GpsDataValidType.values()) {
            if (Objects.equals(value.flag, flag)) {
                return value;
            }
        }
        return INVALID;
    }

    public static boolean isValid(String flag) {
        return get(flag) == VALID;
    }
}
