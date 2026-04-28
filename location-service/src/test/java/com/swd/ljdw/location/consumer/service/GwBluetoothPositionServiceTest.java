package com.swd.ljdw.location.consumer.service;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.location.LocationApplication;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@ActiveProfiles("test")
@RunWith(SpringRunner.class)
@SpringBootTest(classes = LocationApplication.class)
class GwBluetoothPositionServiceTest {

    @Autowired
    private GwBluetoothPositionService gwBluetoothPositionService;

    @Test
    public void testHandle() {
        String posStr = "{\"alarmSet\":[],\"altitude\":0,\"bluetoothInfoList\":[],\"dir\":0,\"exDataMap\":{\"bluetooth\":\"{\\\"E2BDBC033FE6\\\":{\\\"res\\\":\\\"117\\\",\\\"t\\\":\\\"29\\\",\\\"v\\\":\\\"3.6\\\"},\\\"DF36CB4B3410\\\":{\\\"heavyDutyVoltage\\\":\\\"25380\\\",\\\"v\\\":\\\"3.9\\\",\\\"heavyDutyMark\\\":\\\"0\\\",\\\"heavyDutyValue\\\":\\\"0\\\"},\\\"EC3D93DE77F0\\\":{\\\"res\\\":\\\"5120\\\",\\\"t\\\":\\\"23\\\",\\\"v\\\":\\\"3.6\\\"}}\"},\"imei\":\"353994713885082\",\"isPointed\":true,\"lat\":23.168718,\"lon\":23.168718,\"longTime\":1756192977000,\"pointDt\":\"2025-08-26 07:22:57\",\"pointType\":1,\"speed\":0,\"status\":\"\",\"wifiInfoList\":[]}";
        GwPosition position = JSON.parseObject(posStr, GwPosition.class);
        gwBluetoothPositionService.positionHandle(position);
    }

}