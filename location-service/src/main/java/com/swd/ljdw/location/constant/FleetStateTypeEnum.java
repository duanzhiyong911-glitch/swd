package com.swd.ljdw.location.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FleetStateTypeEnum {
    /**
     * 统计类型(0:ACC开启统计、1:ACC关闭统计、2:超速统计、3:怠速统计、4:AC开统计、5:离线统计)
     */
    ACC_ON(0, "ACC开启统计"),
    ACC_OFF(1, "ACC关闭统计"),
    OVERSPEED_STATISTICS(2, "超速统计"),
    IDLING(3, "怠速统计"),
    AC_ON(4, "AC开统计"),
    OFF_LINE(5, "离线统计"),
    ;


    /**
     * 速度区间
     */
    private final Integer statusType;
    /**
     * 最低速度，闭区间
     */
    private final String desc;
}
