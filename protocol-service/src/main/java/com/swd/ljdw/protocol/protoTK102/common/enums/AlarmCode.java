package com.swd.ljdw.protocol.protoTK102.common.enums;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/24
 */
public enum AlarmCode {
    /**
     * ACC熄火报警
     */
    POWER_OFF("0", AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE),
    // ACCIDENT("1", ),
    /**
     * SOS求救
     */
    SOS("2", AlarmTypeConstant.ALARM_TYPE_SOS),
    // ANTI_THEFT("3", ),
    // LOWER_SPEED("4", ),
    /**
     * 超速报警
     */
    OVER_SPEED("5", AlarmTypeConstant.ALARM_TYPE_OVER_SPEED),
    /**
     * 出电子围栏告警
     */
    FENCE_OUT("6", AlarmTypeConstant.ALARM_TYPE_FENCE_OUT),
    /**
     * 震动报警
     */
    VIBRATION("7", AlarmTypeConstant.ALARM_TYPE_SHAKING),
    /**
     * 低电报警
     */
    LOW_POWER("8", AlarmTypeConstant.ALARM_TYPE_POWER_LACK);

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
