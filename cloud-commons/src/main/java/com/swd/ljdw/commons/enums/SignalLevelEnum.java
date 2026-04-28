package com.swd.ljdw.commons.enums;

import com.swd.ljdw.commons.constant.PositionEumDef;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * 信号强度枚举
 *
 * @author lrk
 * @date 2025/12/15
 */
@Getter
@AllArgsConstructor
public enum SignalLevelEnum {

    UNKNOWN(-1, 481),

    /**
     * 无信号
     */
    NO_SIGNAL(PositionEumDef.GMS_SIGNAL_LEVEL_NOSIGNAL, 1475),

    /**
     * 极弱
     */
    VERY_WEAK(PositionEumDef.GMS_SIGNAL_LEVEL_ONE_GRID, 1476),

    /**
     * 弱
     */
    WEAK(PositionEumDef.GMS_SIGNAL_LEVEL_TWO_GRID, 1477),

    /**
     * 中
     */
    MIDDLE(PositionEumDef.GMS_SIGNAL_LEVEL_THREE_GRID, 1478),

    /**
     * 强
     */
    STRONG(PositionEumDef.GMS_SIGNAL_LEVEL_FULL_GRID, 1479);

    private final Integer type;
    private final Integer transCode;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (SignalLevelEnum value : SignalLevelEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static Integer getTransCodeByType(Integer type) {
        return Arrays.stream(SignalLevelEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }
}
