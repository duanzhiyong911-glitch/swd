package com.swd.ljdw.protocol.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.PositionLatitude;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.service.PositionRedisService;
import com.swd.ljdw.protocol.service.PositionTransferService;
import com.swd.ljdw.protocol.service.TerminalCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2022/4/24
 */
@Slf4j
@Component
public class UnknownPositionTransferServiceImpl implements PositionTransferService {
    @Autowired
    private TerminalCacheService terminalCacheService;

    @Autowired
    private PositionRedisService positionRedisService;

    @Override
    public int supportPointType() {
        return LocationEumDef.POINT_TYPE_UNKNOWN;
    }

    @Override
    public Position transfer(PositionLatitude positionLatitude, Position position) {
        String imei = position.getImei();
        Terminal ter = terminalCacheService.getTypeByImei(imei);
        //20210331 初次定位若为“未定位”需过滤
        if (Objects.isNull(positionLatitude)) {
            log.warn("imei={},定位类型未知，无前一次定位复用，\n新数据={}", imei, JSONObject.toJSONString(position));
            return null;
        }
        //S13-B阿里云设备，不过滤未定位数据；
        //20210621 S05不解析未定位类型的定位数据
        if (!MachineTypeEnum.UNKNOWN_POINT_TYPE_WITHOUT_FILTERING.contains(ter.getMachineTypeId())) {
            return null;
        }
        Position prePosition = positionRedisService.getPrePosition(imei);
        if (prePosition != null){
            if (MachineTypeEnum.UNKNOWN_POINT_TYPE_REUSE_LAST_POS.contains(ter.getMachineTypeId())) {
                reuseLastPos(prePosition, position);
            }
            if (MachineTypeEnum.G480_SERIES.contains(ter.getMachineTypeId())) {
                reusePretPos(prePosition, position);
            }
        }
        position.setCalculateType(LocationEumDef.POINT_TYPE_GPS);
        return position;
    }

    private void reuseLastPos(Position prePosition, Position position) {
        position.setLat(prePosition.getLat());
        position.setLon(prePosition.getLon());
        position.setPointType(prePosition.getPointType());
        log.warn("复用上次定位位置[reuseLastPos]，prePos:[{}]，pos:[{}]", prePosition, position);
    }

    private void reusePretPos(Position prePosition, Position position) {
        BeanUtils.copyProperties(prePosition,position);
        log.warn("复用上次定位位置[reuseLastPos]，prePos:[{}]，pos:[{}]", prePosition, position);
    }

}
