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
 * 充电状态枚举
 *
 * @author lrk
 * @date 2025/12/15
 */
@Getter
@AllArgsConstructor
public enum TerminalChargingStatusEnum {

    UNKNOWN("-1", 481),

    /**
     * 未充电
     */
    NOT_CHARGING(PositionEumDef.EXT_TERMINAL_CHARGING_STATUS_NOT_CHARGING, 1483),

    /**
     * 充电中
     */
    CHARGING(PositionEumDef.EXT_TERMINAL_CHARGING_STATUS_CHARGING, 1484);

    private final String type;
    private final Integer transCode;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (TerminalChargingStatusEnum value : TerminalChargingStatusEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static Integer getTransCodeByType(String type) {
        return Arrays.stream(TerminalChargingStatusEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }
}
