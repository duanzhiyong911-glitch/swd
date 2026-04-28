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
 * 充电方式枚举
 *
 * @author lrk
 * @date 2025/12/15
 */
@Getter
@AllArgsConstructor
public enum ChargingModeEnum {

    UNKNOWN("-1", 481),

    /**
     * 默认
     */
    DEFAULT(PositionEumDef.EXT_CHARGING_MODE_0, 481),

    /**
     * 车载充电
     */
    ON_BOARD_CHARGING(PositionEumDef.EXT_CHARGING_MODE_1, 1480),

    /**
     * Type-C充电
     */
    TYPE_C_CHARGING(PositionEumDef.EXT_CHARGING_MODE_2, 1481),

    /**
     * 太阳能充电
     */
    SOLAR_CHARGING(PositionEumDef.EXT_CHARGING_MODE_3, 1482);

    private final String type;
    private final Integer transCode;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (ChargingModeEnum value : ChargingModeEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static Integer getTransCodeByType(String type) {
        return Arrays.stream(ChargingModeEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }
}
