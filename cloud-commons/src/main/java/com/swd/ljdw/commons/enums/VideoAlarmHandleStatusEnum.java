package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author lrk
 * @date 2025/5/21
 */
@Getter
@AllArgsConstructor
public enum VideoAlarmHandleStatusEnum {

    UNKNOWN(-1, "未知", "Unknown", 0),
    PENDING(1, "未解决", "Unresolved", 0),
    RESOLVED(2, "已解决", "Resolved", 0);

    private Integer type;
    private String desc;
    private String enDesc;
    private Integer transCode;

    public static Integer getTransCodeByType(Integer type) {
        return Arrays.stream(VideoAlarmHandleStatusEnum.values())
                .filter(v -> Objects.equals(type, v.getType()))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }
}
