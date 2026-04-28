package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.feign.CarService;
import com.swd.ljdw.alarm.service.DoorEventStatService;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 开门关记录，无告警，只入库
 *
 * @author lrk
 * @date 2025/11/24
 */
@Service
public class DoorEventStatProducer implements PlatformAlarmProducer {

    @Autowired
    private CarService carService;
    @Autowired
    private DoorEventStatService doorEventStatService;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        // 有门磁状态时才处理
        Map<String, String> exDataMap = position.getExDataMap();
        return exDataMap.containsKey(PositionEumDef.DOOR_CONTACT_1_STATE) || exDataMap.containsKey(PositionEumDef.DOOR_CONTACT_2_STATE);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        handleDoorEvent(prePosition, position, PositionEumDef.DOOR_CONTACT_1_STATE, BluetoothBizType.DOOR_CONTACT_1);
        handleDoorEvent(prePosition, position, PositionEumDef.DOOR_CONTACT_2_STATE, BluetoothBizType.DOOR_CONTACT_2);
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    private void handleDoorEvent(PositionDto prePosition, PositionDto position, String dcType, BluetoothBizType bizType) {
        if (position.getExDataMap().containsKey(dcType)) {
            String doorContactState = position.getExDataMap().get(dcType);
            // 当前蓝牙包门磁状态是开
            if (StringUtils.equals(doorContactState, "1")) {
                String preDoorContactState;
                if (Objects.isNull(prePosition)) {
                    preDoorContactState = "0";
                } else {
                    preDoorContactState = prePosition.getExDataMap().get(dcType);
                }

                // 无上一个蓝牙包或者上一个蓝牙包门磁状态是关
                if (StringUtils.equals(preDoorContactState, "0")) {
                    Long carId = carService.getCarIdByImei(position.getImei()).getData();
                    doorEventStatService.save(position, bizType, carId);
                }

                // 当前蓝牙包门磁状态是关
            } else {
                if (Objects.nonNull(prePosition)) {
                    String preDoorContactState = prePosition.getExDataMap().get(dcType);
                    // 上一个蓝牙包门磁状态是开
                    if (StringUtils.equals(preDoorContactState, "1")) {
                        Long carId = carService.getCarIdByImei(position.getImei()).getData();
                        doorEventStatService.updateLastRecord(position, bizType, carId);
                    }
                }
            }
        }
    }

}
