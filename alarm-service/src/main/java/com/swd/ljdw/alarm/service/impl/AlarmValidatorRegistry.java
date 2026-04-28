package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.service.AlarmValidator;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 报警类型校验器注册接口
 */
@Component
public class AlarmValidatorRegistry {

    @Resource
    private List<AlarmValidator> alarmValidators;

    private final Map<Integer, AlarmValidator> validatorMap = new HashMap<>();

    @PostConstruct
    public void init() {
        for (AlarmValidator validator : alarmValidators) {
            validatorMap.put(validator.getAlarmType(), validator);
        }
    }

    public AlarmValidator getValidator(Integer alarmType) {
        if (alarmType == null) {
            throw new IllegalArgumentException("[AlarmValidatorRegistry] alarmType is null");
        }
        return Optional.ofNullable(validatorMap.get(alarmType)).orElse(validatorMap.get(DefaultAlarmValidator.ALARM_TYPE_DEFAULT));
    }
}
