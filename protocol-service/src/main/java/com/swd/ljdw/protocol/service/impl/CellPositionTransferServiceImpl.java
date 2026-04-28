package com.swd.ljdw.protocol.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.config.ConsumerConfig;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.PositionLatitude;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.service.PositionRedisService;
import com.swd.ljdw.protocol.service.PositionTransferService;
import com.swd.ljdw.protocol.service.TerminalCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/4/24
 */
@Slf4j
@Component
public class CellPositionTransferServiceImpl implements PositionTransferService {
    @Autowired
    private TerminalCacheService terminalCacheService;

    @Autowired
    private PositionRedisService positionRedisService;

    @Autowired
    private ConsumerConfig consumerConfig;


    @Override
    public int supportPointType() {
        return LocationEumDef.POINT_TYPE_CELL;
    }

    @Override
    public Position transfer(PositionLatitude positionLatitude, Position position) {
        Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
        Integer machineTypeId = ter.getMachineTypeId();

        if (!MachineTypeEnum.LBS_LOCATION_MACHINE_IDS.contains(machineTypeId)) {
            log.warn("imei={},暂不处理的定位类型={}，原始数据={}", position.getImei(), position.getPointType(), position);
            return null;
        }
        if (consumerConfig.getLbsLocationOnlyFirstAllowMachineIds().contains(machineTypeId) && Objects.nonNull(positionLatitude)) {
            log.warn("非初次定位，imei={},暂不处理的定位类型={}，原始数据={}", position.getImei(), position.getPointType(), position);
            return null;
        }
        if (MachineTypeEnum.CELL_POINT_TYPE_REUSE_LAST_POS.contains(machineTypeId) && Objects.nonNull(positionLatitude)) {
            Position prePosition = positionRedisService.getPrePosition(position.getImei());
            if (prePosition != null){
                reuseLastPos(prePosition, position);
                if (positionLatitude != null){
                    position.setCalculateType(LocationEumDef.POINT_TYPE_GPS);
                }
            }
            return position;
        }
        if (position.getLbsInfo() == null) {
            log.warn("imei={},定位类型为基站定位{}，基站数据不存在，原始数据={}", position.getImei(), position.getPointType(), position);
            return null;
        }

        LbsInfo lbsInfo = position.getLbsInfo();

        if (lbsInfo.getMnc() == null || lbsInfo.getMcc() == null || lbsInfo.getLac() == null || lbsInfo.getCellId() == null) {
            log.warn("imei={},定位类型为基站定位，基站数据不完整，原始数据={}", position.getImei(), position);
            return null;
        }

        //碧桂园总部的设备，基站定位特殊处理
        List<String> excludeCellIds = terminalCacheService.getExcludeCellIds(position.getImei());
        if (excludeCellIds != null && excludeCellIds.size() > 0 && excludeCellIds.contains(lbsInfo.getCellId().toString())) {
            log.warn("imei={},基站定位，基站ID命中排除名单={},原始数据={}", position.getImei(), JSONObject.toJSONString(excludeCellIds), position);
            return null;
        }

        position.setCalculateType(LocationEumDef.POINT_TYPE_CELL);
        return position;

    }

    private void reuseLastPos(Position prePosition, Position position) {
        position.setLat(prePosition.getLat());
        position.setLon(prePosition.getLon());
        position.setPointType(prePosition.getPointType());
        log.warn("复用上次定位位置[reuseLastPos]，prePos:[{}]，pos:[{}]", prePosition, position);
    }

}
