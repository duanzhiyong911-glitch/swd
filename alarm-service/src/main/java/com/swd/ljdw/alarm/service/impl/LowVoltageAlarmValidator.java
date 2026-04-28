package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.alarm.service.AlarmValidator;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import org.springframework.stereotype.Component;

/**
 * 低压报警校验器
 */
@Component
public class LowVoltageAlarmValidator implements AlarmValidator {
    @Override
    public boolean validate(CarAlarmSwitchDto carAlarmSwitch) {
        // 校验默认值
        if (BooleanUtil.isTrue(carAlarmSwitch.getIsOpen())) {
            if (StrUtil.isBlank(carAlarmSwitch.getValue())) {
                throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
            }
            // 校验正整数
            if (!NumberUtil.isInteger(carAlarmSwitch.getValue()) || Integer.parseInt(carAlarmSwitch.getValue()) <= 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }

        }
        return true;
    }

    @Override
    public Integer getAlarmType() {
        return CarAlarmSwitchConstant.CAR_ALARM_SWITCH_LOW_VOLTAGE;
    }
}
