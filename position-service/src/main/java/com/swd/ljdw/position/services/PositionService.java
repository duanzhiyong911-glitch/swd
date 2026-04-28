package com.swd.ljdw.position.services;

import com.swd.ljdw.commons.pojo.BluetoothPosition;
import com.swd.ljdw.position.entity.Position;

import java.util.List;

/**
 * 位置轨迹service
 *
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface PositionService {


    void insertBatch(List<Position> positions);

    void insertBluetoothBatch(List<BluetoothPosition> positions);

}