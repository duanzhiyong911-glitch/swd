package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.BruneiTeamStatusTypeConstant;
import com.swd.ljdw.commons.constant.MachineAlarmSwitch;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Description 怠速平台报警
 * @Author ZCone
 * @Since 2023/7/31 18:30
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IdleSpeedPlatformAlarmProducer extends AbstractPlatformAlarmProducer {

    private final RedisService redisService;

    private static final Integer ALARM_TYPE_IDLE_ALARM = AlarmTypeConstant.ALARM_TYPE_IDLE_ALARM;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        CarAlarmSwitch carAlarmSwitch = carAlarmSwitchMap.get(MachineAlarmSwitch.IDLE_ALARM);
        Boolean idleAlarmSwitch = carAlarmSwitch.getIsOpen();
        if (idleAlarmSwitch == null) {
            idleAlarmSwitch = false;
        }

        return notSupportStatus(position)
                && notSupportOldData(position) && idleAlarmSwitch;
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        String imei = position.getImei();
        String continuousState = redisService.get(RedisConstant.getTerHashId(imei), RedisConstant.CONTINUOUS_STATE);
        String idleAlarmStatus = redisService.get(RedisConstant.getTerHashId(imei), RedisConstant.IDLE_ALARM);
        // 是否是怠速状态
        boolean idleAlarm = BruneiTeamStatusTypeConstant.IDLE_CAR.equals(continuousState);
        // 是否触发过怠速报警标志
        boolean idleAlarmFlag = BruneiTeamStatusTypeConstant.IDLE_ALARM.equals(idleAlarmStatus);

        //怠速，并且当前没有怠速报警的标志锁
        if (idleAlarm && !idleAlarmFlag) {
            //产生怠速报警
            redisService.set(RedisConstant.getTerHashId(imei), RedisConstant.IDLE_ALARM, BruneiTeamStatusTypeConstant.IDLE_ALARM);
            //产生怠速定位exData
            handleIdleExData(position);
            log.info("产生怠速报警{}", JSON.toJSONString(position));
            return getAlarm(ALARM_TYPE_IDLE_ALARM);
        }

        //如果是正在怠速报警中
        if (idleAlarmFlag) {
            handleIdleExData(position);
        }

        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    /**
     * 添加怠速中的标识到position
     *
     * @param position
     */
    private void handleIdleExData(PositionDto position) {
        String alarmPos = RedisConstant.IDLE_ALARM_POS + "=" + BruneiTeamStatusTypeConstant.IDLE_ALARM;
        if (StringUtils.isBlank(position.getExData())) {
            position.setExData(alarmPos);
        } else {
            position.setExData(position.getExData() + ";" + alarmPos);
        }
    }
}