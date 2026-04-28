package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.device.entity.CarBluetooth;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;

import java.util.List;
import java.util.Map;

/**
 * @author lrk
 * @date 2025/8/29
 */
public interface CarBluetoothService extends IService<CarBluetooth> {

    CarBluetooth getByCarIdAndBizType(Long carId, BluetoothBizType bizType);

    CarBluetooth getByImeiAndBizType(String imei, BluetoothBizType bizType);

    /**
     * 关闭设备蓝牙模块
     */
    void disableByCarAndBizType(Long carId, String imei, Integer type, String mac);

    /**
     * 开启蓝牙设备模块
     *
     * @param carId  设备ID
     * @param imei   设备IMEI
     * @param type   蓝牙模块业务类型
     * @param mac    蓝牙模块MAC地址
     * @param isOpen 开关（比如载重开关、副油箱开关）
     */
    void enableByCarAndBizTypeAndMac(Long carId, String imei, Integer type, String mac, Boolean isOpen);

    /**
     * 开启蓝牙设备模块
     *
     * @param carId  设备ID
     * @param imei   设备IMEI
     * @param type   蓝牙模块业务类型
     * @param mac    蓝牙模块MAC地址
     * @param serNo  配对指令序列号
     * @param name   名称，比如门名称
     */
    void enableByCarAndBizTypeAndMac(Long carId, String imei, Integer type, String mac, String serNo, String name);

    List<CarBluetooth> listEnableBluetooth(Long carId);

    List<CarBluetooth> listBluetoothByCarId(Long carId);

    /**
     * 从本地缓存判断蓝牙模块是否有开启
     */
    boolean isEnable(String imei, BluetoothBizType bizType);

    Long getEnableBluetoothCountByBizType(List<Integer> bizTypes);

    List<CarBluetooth> getOilBluetoothListByPage(Map<String, Object> page);

    List<CarBluetooth> getEnableBluetoothListByCarIdAndBizTypes(Long carId, List<Integer> types);

    List<CarBluetooth> getEnableBluetoothListByCarId(Long carId);

    /**
     * 替换载重、油量等数据为最后一次蓝牙包里的值
     */
    String handleBluetoothInfo(MonitorStatusVo statusVo, String exData, int machineType, String imei);

    String getEnableMacByBizType(String imei, BluetoothBizType bizType);

    void checkIfExist(String mac, BluetoothBizType bizType, Long carId);

    void deleteByCarIds(List<Long> carIds);

    List<CarBluetooth> listAllEnableBluetooth();

}

