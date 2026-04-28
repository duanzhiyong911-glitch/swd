package com.swd.ljdw.protocol.protoTK102.common.enums;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/26
 */
public enum MileageValidType {

    /** 无效，flag的值无效，除了L代表有效，其余均无效，填null是为了占位 */
    INVALID("null", "无效"),
    /** 有效 */
    VALID("L", "有效");

    /** 标识 */
    private final String flag;
    /** 描述 */
    private final String desc;

    MileageValidType(String flag, String desc) {
        this.flag = flag;
        this.desc = desc;
    }

    public static MileageValidType get(String flag) {
        return Objects.equals(flag,VALID.flag) ? VALID : INVALID;
    }

    public static boolean isValid(String flag) {
        return get(flag) == VALID;
    }
}
