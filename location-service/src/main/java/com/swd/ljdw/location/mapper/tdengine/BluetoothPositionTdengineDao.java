package com.swd.ljdw.location.mapper.tdengine;

import com.swd.ljdw.commons.pojo.BluetoothPosition;
import com.swd.ljdw.location.entity.po.Position;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * 蓝牙包时序DAO
 *
 * @author lrk
 */
@Mapper
public interface BluetoothPositionTdengineDao {

    /**
     * 批量插入蓝牙模块position表
     */
    void insertBluetoothBatch(Map<String, Object> params);


    /**
     * 轨迹查询
     *
     * @param params
     * @return
     */
    List<BluetoothPosition> getByMacAndTime(Map<String, Object> params);

    /**
     * 轨迹查询
     *
     * @param params
     * @return
     */
    List<BluetoothPosition> getByMacsAndTime(Map<String, Object> params);

    List<Position> getLoadListByImeiAndTime(Map<String, Object> params);

}