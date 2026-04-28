package com.swd.ljdw.api.helper;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.api.pojo.location.api.CarBluetoothDTO;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.pojo.BluetoothEnableStatusDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/11/21
 */
@Slf4j
@Service
public class BluetoothHelper {

    private static volatile Boolean ALREADY_INIT;

    @Autowired
    private ObjectProvider<RemoteCarBluetoothService> objectProvider;

    /**
     * 启用的蓝牙模块类型 --> imei
     */
    private final Map<Integer, Set<String>> enableCache = new ConcurrentHashMap<>();

    /**
     * 判断是否处于蓝牙模式
     */
    public boolean isEnable(String imei, BluetoothBizType bizType) {
        init();

        Set<String> imeis = enableCache.get(bizType.getType());
        if (CollectionUtils.isEmpty(imeis)) {
            return false;
        }
        return imeis.contains(imei);
    }

    /**
     * 更新蓝牙启用状态缓存
     */
    public void updateEnableCache(BluetoothEnableStatusDto bluetoothEnableStatusDto) {
        init();

        log.info("更新蓝牙模块启用状态，bluetoothEnableStatusDto: [{}]", JSON.toJSONString(bluetoothEnableStatusDto));
        // 基本没有并发，不加锁
        if (bluetoothEnableStatusDto.isEnable()) {
            enableCache.get(bluetoothEnableStatusDto.getBizType()).add(bluetoothEnableStatusDto.getImei());
        } else {
            enableCache.get(bluetoothEnableStatusDto.getBizType()).remove(bluetoothEnableStatusDto.getImei());
        }
        log.info("更新蓝牙模块启用状态完成，bluetoothEnableStatusDto: [{}]", JSON.toJSONString(bluetoothEnableStatusDto));
    }

    private void init() {
        if (Objects.isNull(ALREADY_INIT)) {
            synchronized (BluetoothHelper.class) {
                if (Objects.isNull(ALREADY_INIT)) {
                    for (BluetoothBizType bluetoothBizType : BluetoothBizType.values()) {
                        enableCache.put(bluetoothBizType.getType(), new HashSet<>());
                    }

                    objectProvider.ifAvailable(service -> {
                        List<CarBluetoothDTO> carBluetooth = service.listAllEnableBluetooth();
                        Map<Integer, Set<String>> bizType2Imei = carBluetooth.stream()
                                .collect(Collectors.groupingBy(CarBluetoothDTO::getBizType, Collectors.mapping(CarBluetoothDTO::getImei, Collectors.toSet())));
                        bizType2Imei.forEach(enableCache::replace);
                        ALREADY_INIT = true;
                    });

                    log.info("完成初始化启用的蓝牙模块的缓存");
                }
            }
        }
    }

}
