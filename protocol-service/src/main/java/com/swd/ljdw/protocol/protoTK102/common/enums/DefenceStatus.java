package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/26
 */
public enum DefenceStatus {
    /** 未设防 */
    CANCEL_DEFENCE("0", "未设防"),
    /** 设防 */
    DEFENCE("1", "设防");

    private final String code;
    private final String desc;

    DefenceStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static DefenceStatus get(String code) {
        for (DefenceStatus value : DefenceStatus.values()) {
            if (Objects.equals(value.code,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + DefenceStatus.class.getSimpleName() + "枚举值" + code);
    }

    public static boolean isDefence(String code) {
        return get(code) == DEFENCE;
    }
}
