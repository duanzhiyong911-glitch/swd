package com.swd.ljdw.protocol.protoSuntech.common.enums;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/24
 */
public enum AlarmCode {
    /** 超速告警 */
    OVER_SPEED("1", AlarmTypeConstant.ALARM_TYPE_OVER_SPEED),
    /** 出围栏告警 */
    FENCE_OUT("5", AlarmTypeConstant.ALARM_TYPE_FENCE_OUT),
    /** 入围栏告警 */
    FENCE_IN("6", AlarmTypeConstant.ALARM_TYPE_FENCE_IN),
    /** 低电告警 */
    LOW_POWER("14", AlarmTypeConstant.ALARM_TYPE_POWER_LACK),
    /** 震动告警 */
    SHAKING("15", AlarmTypeConstant.ALARM_TYPE_SHAKING),
    /** 碰撞告警 */
    CRASH("16", AlarmTypeConstant.ALARM_TYPE_CRASH);

    private final String alarmCode;
    private final int alarmType;

    AlarmCode(String alarmCode, int alarmType) {
        this.alarmCode = alarmCode;
        this.alarmType = alarmType;
    }

    public static int getAlarmType(String alarmCode) {
        for (AlarmCode value : AlarmCode.values()) {
            if (Objects.equals(value.alarmCode, alarmCode)) {
                return value.alarmType;
            }
        }
        throw new IllegalArgumentException("无对应" + AlarmCode.class.getSimpleName() + "枚举值" + alarmCode);
    }

    public static String getAlarmCode(int alarmType) {
        for (AlarmCode value : AlarmCode.values()) {
            if (Objects.equals(value.alarmType, alarmType)) {
                return value.alarmCode;
            }
        }
        throw new IllegalArgumentException("无对应" + AlarmCode.class.getSimpleName() + "枚举值" + alarmType);
    }
}
