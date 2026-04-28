package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/26
 */
public enum AccStatus {
    /** 关闭 */
    CLOSE("0", "关闭"),
    /** 开启 */
    OPEN("1", "开启");

    private final String code;
    private final String desc;

    AccStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AccStatus get(String code) {
        for (AccStatus value : AccStatus.values()) {
            if (Objects.equals(value.code,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + AccStatus.class.getSimpleName() + "枚举值" + code);
    }

    public static boolean isOpen(String code) {
        return get(code) == OPEN;
    }
}
