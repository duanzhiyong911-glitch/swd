package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/26
 */
public enum OilStatus {
    /** 储备 */
    RESERVE("0", "储备"),
    /** 断油 */
    CUT_OFF("1", "断油");

    private final String code;
    private final String desc;

    OilStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OilStatus get(String code) {
        for (OilStatus value : OilStatus.values()) {
            if (Objects.equals(value.code,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + OilStatus.class.getSimpleName() + "枚举值" + code);
    }

    public static boolean isCutOff(String code) {
        return get(code) == CUT_OFF;
    }
}
