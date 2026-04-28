package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/4/18
 */
public abstract class AbstractPlatformAlarmProducer implements PlatformAlarmProducer {

    @Autowired
    private ConsumerConfig consumerConfig;

    @Override
    public boolean satisfyTheAlarmInterval(Integer alarmTypeId, String alarmTime, Map<String, String> lastAlarmsTime) {
        String lastTime = lastAlarmsTime.get(Objects.toString(alarmTypeId));
        return StringUtils.isBlank(lastTime)
                || DateTimeUtil.diffSeconds(alarmTime, lastTime) > consumerConfig.getAlarmIntervalSecond();
    }
}
