package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/26
 */
public enum MainPower {

    /** 开启 */
    OPEN("0", "开启"),
    /** 关闭 */
    SHUTDOWN("1", "关闭");

    private final String code;
    private final String desc;

    MainPower(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MainPower get(String code) {
        for (MainPower value : MainPower.values()) {
            if (Objects.equals(value.code,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + MainPower.class.getSimpleName() + "枚举值" + code);
    }

    public static boolean isOpen(String code) {
        return get(code) == OPEN;
    }
}
