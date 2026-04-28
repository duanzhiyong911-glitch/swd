package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/26
 */
public enum WeighStatus {
    /** 状态校验不工作 */
    NOT_FUNCTION("0", "状态校验不工作"),
    /** 轻 */
    LIGHT("1", "轻"),
    /** 重 */
    HEAVY("2", "重");

    private final String code;
    private final String desc;

    WeighStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static WeighStatus get(String code) {
        for (WeighStatus value : WeighStatus.values()) {
            if (Objects.equals(value.code,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + WeighStatus.class.getSimpleName() + "枚举值" + code);
    }
}
