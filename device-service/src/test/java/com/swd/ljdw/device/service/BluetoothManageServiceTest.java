package com.swd.ljdw.device.service;

import com.google.common.collect.Lists;
import com.swd.ljdw.commons.enums.BluetoothType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.DeviceApplication;
import com.swd.ljdw.device.entity.dto.req.BluetoothPairReq;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author lrk
 * @date 2025/11/27
 */
@ActiveProfiles("test")
@RunWith(SpringRunner.class)
@SpringBootTest(classes = DeviceApplication.class)
public class BluetoothManageServiceTest {

    @Autowired
    private BluetoothManageService bluetoothManageService;

    @Test
    public void testPairBluetooth() {
        BluetoothPairReq bluetoothPairReq = new BluetoothPairReq();
        bluetoothPairReq.setCarId(1972596076091277312L);
        bluetoothPairReq.setBluetoothType(BluetoothType.DOOR_CONTACT.getType());
        BluetoothPairReq.MacInfo macInfo = new BluetoothPairReq.MacInfo();
        macInfo.setMac("001122334455");
        macInfo.setDoorContactNumber(1);
        macInfo.setDoorName("门1");
        bluetoothPairReq.setMacInfoList(Lists.newArrayList(macInfo));

        TokenUser tokenUser = new TokenUser();
        tokenUser.setUserId(1985896527448506368L);
        tokenUser.setUserType(1);

        bluetoothManageService.pairBluetooth(bluetoothPairReq, tokenUser);
    }

    @Test
    public void testUnpairBluetooth() {
        BluetoothPairReq bluetoothPairReq = new BluetoothPairReq();
        bluetoothPairReq.setCarId(1972596076091277312L);
        bluetoothPairReq.setBluetoothType(BluetoothType.DOOR_CONTACT.getType());
        BluetoothPairReq.MacInfo macInfo = new BluetoothPairReq.MacInfo();
        macInfo.setMac("001122334455");
        macInfo.setDoorContactNumber(1);
        macInfo.setDoorName("门1");
        bluetoothPairReq.setMacInfoList(Lists.newArrayList(macInfo));

        TokenUser tokenUser = new TokenUser();
        tokenUser.setUserId(1985896527448506368L);
        tokenUser.setUserType(1);

        bluetoothManageService.unpairBluetooth(bluetoothPairReq, tokenUser);
    }

}
