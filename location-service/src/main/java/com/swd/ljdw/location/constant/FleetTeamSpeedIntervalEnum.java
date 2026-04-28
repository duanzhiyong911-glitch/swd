package com.swd.ljdw.location.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zcone
 */
@Getter
@AllArgsConstructor
public enum FleetTeamSpeedIntervalEnum {
    SPEED_INTERVAL_0(0, 0, 40),
    SPEED_INTERVAL_1(1, 40, 60),
    SPEED_INTERVAL_2(2, 60, 80),
    SPEED_INTERVAL_3(3, 80, Integer.MAX_VALUE)
    ;
    /** 速度区间 */
    private final Integer speedInterval;
    /** 最低速度，闭区间 */
    private final Integer floorSpeed;
    /** 最高速度，开区间 */
    private final Integer upperSpeed;

    public static Integer getSpeedInterval(Integer speed) {
        for (FleetTeamSpeedIntervalEnum speedIntervalEnum : FleetTeamSpeedIntervalEnum.values()) {
            if (speedIntervalEnum.upperSpeed.compareTo(speed) > 0 && speedIntervalEnum.floorSpeed.compareTo(speed) <= 0) {
                return speedIntervalEnum.speedInterval;
            }
        }
        return null;
    }

}
