package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/26
 */
public enum ShockStatus {
    /** 未震动 */
    NO_SHOCK("0", "未震动"),
    /** 震动 */
    SHOCK("1", "震动");

    private final String code;
    private final String desc;

    ShockStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ShockStatus get(String code) {
        for (ShockStatus value : ShockStatus.values()) {
            if (Objects.equals(value.code,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + ShockStatus.class.getSimpleName() + "枚举值" + code);
    }

    public static boolean isShock(String code) {
        return get(code) == SHOCK;
    }
}
