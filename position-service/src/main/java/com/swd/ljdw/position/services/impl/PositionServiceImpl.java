package com.swd.ljdw.position.services.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.commons.pojo.BluetoothPosition;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.position.entity.Position;
import com.swd.ljdw.position.mapper.tdengine.BluetoothPositionTdengineDao;
import com.swd.ljdw.position.mapper.tdengine.PositionTdengineDao;
import com.swd.ljdw.position.services.PositionService;
import com.swd.ljdw.position.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service("positionService")
@Slf4j
public class PositionServiceImpl implements PositionService {

    @Value("${tdengine.pos.filterDay:180}")
    private Integer posFilterDay;
    @Autowired
    private PositionTdengineDao positionTdengineDao;
    @Autowired
    private BluetoothPositionTdengineDao bluetoothPositionTdengineDao;


    @Override
    public void insertBatch(List<Position> positions) {
        Date utcDate = DateTimeUtil.getUTCDate();
        List<Position> filterPositions = new ArrayList<>();
        for (Position position : positions) {
            // 定位时间和当前时间相差180天的不作入库处理
            long betweenMonth = DateUtil.betweenDay(utcDate, DateTimeUtil.StringToDateTime(position.getPointDt()), false);
            if (StringUtil.isBlank(position.getPointDt()) || betweenMonth > posFilterDay) {
                log.info("imei={},定位时间={},该设备数据和当前时间相差180天以上,不作入库处理", position.getImei(), position.getPointDt());
            } else {
                filterPositions.add(position);
            }
        }
        if (CollUtil.isEmpty(filterPositions)) {
            return;
        }
        Map<String, Object> params = new HashMap<>();
        filterPositions = filterPositions.stream().sorted(Comparator.comparing(Position::getImei)).collect(Collectors.toList());
        params.put("list", filterPositions);
        positionTdengineDao.insertBatch(params);
    }

    @Override
    public void insertBluetoothBatch(List<BluetoothPosition> positions) {
        Date utcDate = DateTimeUtil.getUTCDate();
        List<BluetoothPosition> filterPositions = new ArrayList<>();
        for (BluetoothPosition position : positions) {
            // 定位时间和当前时间相差180天的不作入库处理
            long betweenMonth = DateUtil.betweenDay(utcDate, DateTimeUtil.StringToDateTime(position.getPointDt()), false);
            if (StringUtil.isBlank(position.getPointDt()) || betweenMonth > posFilterDay) {
                log.info("imei={},定位时间={},该设备数据和当前时间相差180天以上,不作入库处理", position.getImei(), position.getPointDt());
            } else {
                filterPositions.add(position);
            }
        }
        if (CollUtil.isEmpty(filterPositions)) {
            return;
        }
        setMac(filterPositions);
        Map<String, Object> params = new HashMap<>();
        params.put("list", filterPositions);
        bluetoothPositionTdengineDao.insertBluetoothBatch(params);
    }


    /**
     * 提取exdata里的mac
     *
     * @param positions
     */
    private void setMac(List<BluetoothPosition> positions) {
        if (CollectionUtils.isEmpty(positions)) {
            return;
        }
        positions.forEach(position -> {
            Map<String, String> exDataMap = position.getExDataMap();
            position.setMac(exDataMap.get("mac").replaceAll(":", ""));
        });
    }
}