package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/26
 */
public enum FrontDoorStatus {
    /** 状态校验不工作 */
    NOT_FUNCTION("0", "状态校验不工作"),
    /** 开 */
    OPEN("1", "开"),
    /** 关 */
    CLOSE("2", "关");

    private final String code;
    private final String desc;

    FrontDoorStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static FrontDoorStatus get(String code) {
        for (FrontDoorStatus value : FrontDoorStatus.values()) {
            if (Objects.equals(value.code,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + FrontDoorStatus.class.getSimpleName() + "枚举值" + code);
    }
}
