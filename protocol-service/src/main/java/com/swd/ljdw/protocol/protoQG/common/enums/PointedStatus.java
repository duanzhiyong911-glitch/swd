package com.swd.ljdw.protocol.protoQG.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/11
 */
public enum PointedStatus {
    /** 未定位 */
    NOT_POINTED(0, "未定位"),
    /** 已定位 */
    POINTED(1, "已定位");

    private final Integer code;
    private final String desc;

    PointedStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PointedStatus get(Integer code) {
        for (PointedStatus value : PointedStatus.values()) {
            if (Objects.equals(value.code,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + PointedStatus.class.getSimpleName() + "枚举值" + code);
    }

    public static boolean isPointed(Integer code) {
        return get(code) == POINTED;
    }
}
