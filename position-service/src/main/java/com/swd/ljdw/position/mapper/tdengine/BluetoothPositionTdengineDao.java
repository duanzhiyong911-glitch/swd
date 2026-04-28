package com.swd.ljdw.position.mapper.tdengine;

import org.apache.ibatis.annotations.Mapper;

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

}