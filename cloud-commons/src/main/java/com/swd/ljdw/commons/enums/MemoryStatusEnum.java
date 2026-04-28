package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * @author lrk
 * @date 2025/12/15
 */
@Getter
@AllArgsConstructor
public enum MemoryStatusEnum {

    UNKNOWN(-1, 481),
    NORMAL(0, 403),
    NOT_CONNECTED(2, 1411);

    private final Integer type;
    private final Integer transCode;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (MemoryStatusEnum value : MemoryStatusEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static Integer getTransCodeByType(Integer type) {
        return Arrays.stream(MemoryStatusEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }
}
