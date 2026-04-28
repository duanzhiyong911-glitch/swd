package com.swd.ljdw.protocol.protoQG.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/14
 */
public enum SOSStatus {
    /** 关闭 */
    CLOSE("off", "关闭"),
    /** 开启 */
    OPEN("on", "开启");

    private final String value;
    private final String desc;

    SOSStatus(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static SOSStatus get(String code) {
        for (SOSStatus value : SOSStatus.values()) {
            if (Objects.equals(value.value,code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无对应" + SOSStatus.class.getSimpleName() + "枚举值" + code);
    }

    public static boolean isOpen(String value) {
        return get(value) == OPEN;
    }
}
