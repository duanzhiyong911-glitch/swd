package com.swd.ljdw.location.consumer.service.transfer;

import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.enums.Env;
import com.swd.ljdw.location.consumer.service.GwPositionService;
import com.swd.ljdw.location.consumer.service.TerminalCacheService;
import com.swd.ljdw.location.consumer.service.locparse.BaiduApiService;
import com.swd.ljdw.location.consumer.service.locparse.WifiService;
import com.swd.ljdw.location.consumer.util.BitOperator;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.dto.comsumer.Terminal;
import com.swd.ljdw.location.entity.dto.comsumer.Wifi;
import com.swd.ljdw.location.entity.dto.comsumer.WifiInfo;
import com.swd.ljdw.location.entity.dto.position.Point;
import com.swd.ljdw.location.entity.vo.CarInfoVo;
import com.swd.ljdw.location.service.address.AddressParseHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2022/4/24
 */
@Component
@Slf4j
public class WifiPositionTransferServiceImpl implements PositionTransferService {
    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private WifiService wifiService;
    @Autowired
    private BaiduApiService baiduApiService;
    @Autowired
    private AddressParseHandler addressParseHandler;
    @Autowired
    @Lazy
    private GwPositionService positionService;

    @Value("${spring.profiles.active}")
    private String environment;

    @Override
    public int supportPointType() {
        return PositionEumDef.POINT_TYPE_WIFI;
    }

    @Override
    public GwPosition transfer(GwPosition prePosition, GwPosition position, CarInfoVo carInfoVo) {
//        Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
        Integer machineTypeId = carInfoVo.getMachineTypeId();

        if (!MachineTypeID.wifiLocationMachineIds.contains(machineTypeId)) {
            log.warn("imei={},暂不处理的定位类型={}，原始数据={}", position.getImei(), position.getPointType(), position);
            return null;
        }
        //S13上报的WiFi定位包，已包含经纬度
        //20210621 新增S05、S05L、S15L
        //20211013 新增W15L
        if (MachineTypeID.wifiLocationIncludeLngLat.contains(machineTypeId)) {
            return position;
        }
        List<WifiInfo> wifiInfoList = Optional.of(position)
                .map(GwPosition::getWifiInfoList)
                .orElse(new ArrayList<>());
        // 过滤无效MAC
        wifiInfoList = wifiInfoList.stream()
                .filter(WifiInfo::isValid)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(wifiInfoList)) {
            return null;
        }

        //mac地址转成经纬度
        //先从db拿数据
        Map<Long, Integer> macIdMap = new HashMap<>();

        for (WifiInfo wifiInfo : wifiInfoList) {
            macIdMap.put(BitOperator.bytes2LongLittleEndian(wifiInfo.getOrgMac()), wifiInfo.getSignal());
        }

        Wifi wifi = wifiService.getByWifiIds(macIdMap.keySet());
        if (Objects.nonNull(wifi)) {
            Point fromPoint = new Point(wifi.getLon(), wifi.getLat());
            position.setLon(fromPoint.getX());
            position.setLat(fromPoint.getY());
            return position;
        }

        //db没有，去第三方接口取
        Point point = queryWifiLocation(position);
        if (Objects.isNull(point)) {
            log.error("imei={},调用wifi定位接口失败，原始数据={}", position.getImei(), position);
            return null;
        }

        position.setLon(point.getX());
        position.setLat(point.getY());
        //存db
        batchSaveWifi(point, macIdMap);
        return position;
    }

    private void batchSaveWifi(Point point, Map<Long, Integer> macIdMap) {
        List<Wifi> wifiList = new ArrayList<>();
        macIdMap.keySet().forEach(wifiId -> {
            Wifi wifi = new Wifi();
            wifi.setWifiId(wifiId);
            wifi.setLon(point.getX());
            wifi.setLat(point.getY());
            wifi.setLev(macIdMap.get(wifiId));
            wifi.setCreateTime(new Date());
            wifiList.add(wifi);
        });
        wifiService.insertBatch(wifiList);
    }

    public Point queryWifiLocation(GwPosition position) {
        List<WifiInfo> wifiInfoList = position.getWifiInfoList();
        if (CollectionUtils.isEmpty(wifiInfoList)) {
            return null;
        }
        // 海外WIFI定位使用维智进行解析，涉及到成本费用，目前只开放给配置的imei进行使用
        if (environment.startsWith(Env.ABROAD_PROD.getEnv()) && positionService.isLbsAndWifiAbroadImeiSet(position.getImei())) {
            return addressParseHandler.wifiList2PointAbroad(position.getImei(), wifiInfoList);
        } else {
            return addressParseHandler.wifiList2Point(position.getImei(), wifiInfoList);
        }
//        return baiduApiService.wifiList2Point(position.getImei(), wifiInfoList);
    }
}
