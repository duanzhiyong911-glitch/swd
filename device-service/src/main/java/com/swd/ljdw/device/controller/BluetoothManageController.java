package com.swd.ljdw.device.controller;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.req.BluetoothPairReq;
import com.swd.ljdw.device.entity.dto.res.BluetoothPairRes;
import com.swd.ljdw.device.service.BluetoothManageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lrk
 * @date 2025/11/20
 */
@Slf4j
@RestController
@RequestMapping("bluetoothManage")
public class BluetoothManageController {

    @Autowired
    private BluetoothManageService bluetoothManageService;

    @PostMapping("/pairBluetooth")
    public JsonResult<BluetoothPairRes> pairBluetooth(@RequestBody @Validated BluetoothPairReq bluetoothPairReq,
                                                      @GetSassTokenUser TokenUser tokenUser) {
        log.info("请求配对蓝牙模块，bluetoothPairReq：[{}]", JSON.toJSON(bluetoothPairReq));
        toLowerCase(bluetoothPairReq);
        BluetoothPairRes bluetoothPairRes = bluetoothManageService.pairBluetooth(bluetoothPairReq, tokenUser);
        return JsonResponseUtil.succ(bluetoothPairRes);
    }

    @PostMapping("/unpairBluetooth")
    public JsonResult<BluetoothPairRes> unpairBluetooth(@RequestBody @Validated BluetoothPairReq bluetoothPairReq,
                                            @GetSassTokenUser TokenUser tokenUser) {
        log.info("请求解除配对蓝牙模块，bluetoothPairReq：[{}]", JSON.toJSON(bluetoothPairReq));
        toLowerCase(bluetoothPairReq);
        bluetoothManageService.unpairBluetooth(bluetoothPairReq, tokenUser);
        return JsonResponseUtil.succ();
    }

    private void toLowerCase(BluetoothPairReq bluetoothPairReq) {
        bluetoothPairReq.getMacInfoList().forEach(v -> {
            if (StringUtils.isNotBlank(v.getMac())) {
                v.setMac(v.getMac().toLowerCase());
            }
        });
    }

}
