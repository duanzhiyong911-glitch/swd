package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * 空调状态枚举
 *
 * @author lrk
 * @date 2025/12/15
 */
@Getter
@AllArgsConstructor
public enum AirConditionStatusEnum {

    UNKNOWN(-1, 481),
    CLOSE(0, 400),
    OPEN(1, 321);

    private final Integer type;
    private final Integer transCode;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (AirConditionStatusEnum value : AirConditionStatusEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static Integer getTransCodeByType(Integer type) {
        return Arrays.stream(AirConditionStatusEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }
}
