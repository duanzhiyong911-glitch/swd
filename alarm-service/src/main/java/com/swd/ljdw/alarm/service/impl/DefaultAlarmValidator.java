package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.service.AlarmValidator;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchDto;
import org.springframework.stereotype.Component;

/**
 * 默认校验器
 */
@Component
public class DefaultAlarmValidator implements AlarmValidator {

    public static final Integer ALARM_TYPE_DEFAULT = 0;

    @Override
    public boolean validate(CarAlarmSwitchDto carAlarmSwitch) {
        return true;
    }

    @Override
    public Integer getAlarmType() {
        return ALARM_TYPE_DEFAULT;
    }
}
