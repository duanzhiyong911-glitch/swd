package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;

/**
 * 蓝牙告警处理
 *
 * @author lrk
 */
public interface CarAlarmBluetoothHandleService {

    /**
     * 告警处理
     */
    void handleAlarm(PositionDto position);

}  