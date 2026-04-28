package com.swd.ljdw.alarm.service.impl;


import com.swd.ljdw.alarm.entity.dto.mid.AlarmDto;
import com.swd.ljdw.alarm.entity.dto.mq.CarInfoMsgDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.AlarmHandler;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarInfoConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;

/**
 * @author LSY
 * @since 2023/2/3
 */
@Slf4j
@Component
public class UnpluggedAlarmHandler implements AlarmHandler {
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private RedisUtils redisUtils;

    @Override
    public int handleAlarmId() {
        return AlarmTypeConstant.ALARM_TYPE_TERMINAL_UNPLUGGED;
    }

    @Override
    public void handle(PositionDto prePosition, PositionDto position, AlarmDto alarmDto) {
        String imei = position.getImei();
        log.info("设备{}拔出，置空vin码", imei);
        String pointDt = position.getPointDt();
        CarInfoMsgDto carInfoMsg = new CarInfoMsgDto(imei,
                                                Collections.singletonMap(CarInfoConstant.VIN, ""),
                                                LocalDateTime.parse(pointDt, DateTimeUtil.FULL_DATE_TIME_FORMATTER));
        mqProducer.sendCarInfoMsg(carInfoMsg);
        redisUtils.hset(RedisConstant.getTerHashId(imei), RedisConstant.PLUGGED_STATUS, RedisConstant.PLUGGED_STATUS_UNPLUGGED);
    }
}
