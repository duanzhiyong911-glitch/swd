package com.swd.ljdw.protocol.service.impl;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.PositionLatitude;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.service.PositionTransferService;
import com.swd.ljdw.protocol.service.TerminalCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2022/4/24
 */
@Slf4j
@Component
public class WifiPositionTransferServiceImpl implements PositionTransferService {
    @Autowired
    private TerminalCacheService terminalCacheService;

    @Override
    public int supportPointType() {
        return LocationEumDef.POINT_TYPE_WIFI;
    }

    @Override
    public Position transfer(PositionLatitude positionLatitude, Position position) {
        Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
        Integer machineTypeId = ter.getMachineTypeId();

        if (!MachineTypeEnum.WIFI_LOCATION_MACHINE_IDS.contains(machineTypeId)) {
            log.warn("imei={},暂不处理的定位类型={}，原始数据={}", position.getImei(), position.getPointType(), position);
            return null;
        }
        //S13上报的WiFi定位包，已包含经纬度
        //20210621 新增S05、S05L、S15L
        //20211013 新增W15L
        if (MachineTypeEnum.WIFI_LOCATION_INCLUDE_LNG_LAT.contains(machineTypeId)) {
            position.setCalculateType(LocationEumDef.POINT_TYPE_GPS);
            return position;
        }
        List<WifiInfo> wifiInfoList = Optional.of(position)
                .map(Position::getWifiInfoList)
                .orElse(new ArrayList<>());
        // 过滤无效MAC
        wifiInfoList = wifiInfoList.stream()
                .filter(WifiInfo::isValid)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(wifiInfoList)) {
            return null;
        }
        position.setCalculateType(LocationEumDef.POINT_TYPE_WIFI);
        return position;
    }


}
