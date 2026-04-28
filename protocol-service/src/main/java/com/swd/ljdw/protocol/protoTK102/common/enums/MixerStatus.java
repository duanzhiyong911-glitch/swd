package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/26
 */
public enum MixerStatus {
    /** 状态校验不工作 */
    NOT_FUNCTION("0", "状态校验不工作"),
    /** 顺转 */
    FORWARD("1", "顺转"),
    /** 逆转 */
    REVERSAL("2", "逆转");

    private final String code;
    private final String desc;

    MixerStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MixerStatus get(String code) {
        for (MixerStatus value : MixerStatus.values()) {
            if (Objects.equals(value.code,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + MixerStatus.class.getSimpleName() + "枚举值" + code);
    }
}
