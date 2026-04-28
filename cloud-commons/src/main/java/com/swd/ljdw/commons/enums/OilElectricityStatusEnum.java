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
 * 油电状态枚举
 *
 * @author lrk
 * @date 2025/12/25
 */
@Getter
@AllArgsConstructor
public enum OilElectricityStatusEnum {

    UNKNOWN("-1", 481),

    /**
     * 正常
     */
    ON(PositionEumDef.EXT_OIL_ELECTRICITY_ON, 403),

    /**
     * 断油电
     */
    OFF(PositionEumDef.EXT_OIL_ELECTRICITY_OFF, 60903);

    private final String type;
    private final Integer transCode;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (OilElectricityStatusEnum value : OilElectricityStatusEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static Integer getTransCodeByType(String type) {
        return Arrays.stream(OilElectricityStatusEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }
}
