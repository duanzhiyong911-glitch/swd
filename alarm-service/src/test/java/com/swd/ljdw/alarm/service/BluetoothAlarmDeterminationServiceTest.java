package com.swd.ljdw.alarm.service;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;


@SpringBootTest
@ActiveProfiles("test")
class BluetoothAlarmDeterminationServiceTest {

    @Autowired
    private BluetoothAlarmDeterminationService bluetoothAlarmDeterminationService;

    @Test
    void testHandle() {
        String jsonStr = "{\"alarm\":\"\",\"alarmSet\":[],\"altitude\":0,\"dir\":0,\"exData\":\"heavyDutyValue=3.0;heavyDutyVoltage=36;mac=acada3aea7a0;v=2\",\"exDataMap\":{\"heavyDutyVoltage\":\"36\",\"v\":\"2\",\"heavyDutyValue\":\"3.0\",\"mac\":\"acada3aea7a0\"},\"imei\":\"353994713885082\",\"invalidDelayFlag\":false,\"lat\":23.16871,\"lon\":23.16871,\"longTime\":1757343065000,\"oldDataFlag\":false,\"pointDt\":\"2025-09-08 14:51:05\",\"pointType\":1,\"remark\":\"dt=2025-09-08 07:53:05;\",\"speed\":80,\"status\":\"\",\"terStatusFlag\":false,\"wifiInfoList\":[]}";
        PositionDto positionDto = JSONObject.parseObject(jsonStr, PositionDto.class);
        bluetoothAlarmDeterminationService.alarmDetermination(positionDto);
    }

}