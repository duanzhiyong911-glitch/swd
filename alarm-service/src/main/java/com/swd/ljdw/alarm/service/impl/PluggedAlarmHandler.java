package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.entity.dto.mid.AlarmDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.AlarmHandler;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2023/3/28
 */
@Slf4j
@Component
public class PluggedAlarmHandler implements AlarmHandler {
    @Autowired
    private RedisUtils redisUtils;

    @Override
    public int handleAlarmId() {
        return AlarmTypeConstant.ALARM_TYPE_TERMINAL_INSERT;
    }

    @Override
    public void handle(PositionDto prePosition, PositionDto position, AlarmDto alarmDto) {
        String imei = position.getImei();
        log.info("设备{}插入", imei);
        redisUtils.hset(RedisConstant.getTerHashId(imei), RedisConstant.PLUGGED_STATUS, RedisConstant.PLUGGED_STATUS_INSERT);
    }
}
