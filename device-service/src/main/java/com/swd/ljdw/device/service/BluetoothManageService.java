package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.req.BluetoothPairReq;
import com.swd.ljdw.device.entity.dto.res.BluetoothPairRes;

/**
 * @author lrk
 * @date 2025/11/20
 */
public interface BluetoothManageService {

    /**
     * 配对
     */
    BluetoothPairRes pairBluetooth(BluetoothPairReq bluetoothPairReq, TokenUser tokenUser);

    /**
     * 解除配对
     */
    BluetoothPairRes unpairBluetooth(BluetoothPairReq bluetoothPairReq, TokenUser tokenUser);

}
