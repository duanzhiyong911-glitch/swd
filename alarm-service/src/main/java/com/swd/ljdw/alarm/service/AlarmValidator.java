package com.swd.ljdw.alarm.service;


import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchDto;

/**
 * 报警类型校验器
 */
public interface AlarmValidator {
    default boolean validate(CarAlarmSwitchDto alarmSwitch) {
        // 默认不校验
        return true;
    }

    Integer getAlarmType();
}
