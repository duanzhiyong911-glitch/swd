package com.swd.ljdw.protocol.protoQG.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/26
 */
public enum AccStatus {
    /** 关闭 */
    CLOSE(0, "off", "关闭"),
    /** 开启 */
    OPEN(1, "on", "开启");

    private final Integer code;
    private final String value;
    private final String desc;

    AccStatus(Integer code, String value, String desc) {
        this.code = code;
        this.value = value;
        this.desc = desc;
    }

    public static AccStatus get(Integer code) {
        for (AccStatus value : AccStatus.values()) {
            if (Objects.equals(value.code,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + AccStatus.class.getSimpleName() + "枚举值" + code);
    }

    public static AccStatus get(String code) {
        for (AccStatus value : AccStatus.values()) {
            if (Objects.equals(value.value,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + AccStatus.class.getSimpleName() + "枚举值" + code);
    }

    public static boolean isOpen(Integer code) {
        return get(code) == OPEN;
    }

    public static boolean isOpen(String value) {
        return get(value) == OPEN;
    }
}
