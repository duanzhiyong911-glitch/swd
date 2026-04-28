package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.CarBluetooth;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @author lrk
 * @date 2025/8/29
 */
@Mapper
public interface CarBluetoothMapper extends BaseMapper<CarBluetooth> {

    void disableByCarIdAndBizType(@Param("carId") Long carId, @Param("bizType") Integer bizType, @Param("needWipeMac") boolean needWipeMac);

    void saveOrUpdateByCarIdAndBizTypeAndMac(@Param("carId") Long carId, @Param("bizType") Integer bizType,
                                             @Param("imei") String imei, @Param("mac") String mac,
                                             @Param("isOpen") Boolean isOpen, @Param("pairSerNo") String pairSerNo,
                                             @Param("name") String name);

    List<CarBluetooth> getOilBluetoothListByPage(Map<String, Object> page);
}
