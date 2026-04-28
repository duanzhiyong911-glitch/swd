package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 过期类型
 *
 * @author lrk
 * @date 2025/10/14
 */
@Getter
@AllArgsConstructor
public enum ExpireTypeEnum {

    UNKNOWN(-1, "未知", 0),
    USER_EXPIRE(2, "用户过期", 0),
    PLATFORM_EXPIRE(3, "平台过期", 0);

    private Integer type;
    private String desc;
    private Integer transCode;

    public static Integer getTransCodeByType(Integer type) {
        return Arrays.stream(ExpireTypeEnum.values())
                .filter(v -> Objects.equals(type, v.getType()))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }
}
