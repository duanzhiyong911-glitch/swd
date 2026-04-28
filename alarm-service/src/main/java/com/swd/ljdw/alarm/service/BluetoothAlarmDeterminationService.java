package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;

public interface BluetoothAlarmDeterminationService {
    void alarmDeterminationProcess(PositionDto position);

    void alarmDetermination(PositionDto position);
}
