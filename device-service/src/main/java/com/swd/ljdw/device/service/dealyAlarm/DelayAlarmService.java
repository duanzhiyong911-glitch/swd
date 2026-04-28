package com.swd.ljdw.device.service.dealyAlarm;

import com.swd.ljdw.device.entity.dto.req.MachineTypeReqDto;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmCarConfig;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmInfo;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmTypeConfig;
import com.swd.ljdw.device.entity.pojo.vo.CarAlarmSwitchVo;

import java.util.List;

/**
 * 通用延迟告警服务
 * @author xJh
 * @date 2025/7/1
 **/
public interface DelayAlarmService {
    /**
     * 获取指定告警类型启用延迟的设备型号列表
     * @param alarmId 告警类型ID
     * @return 设备型号列表
     */
    List<Integer> getEnabledMachineTypes(Integer alarmId);

    /**
     * 处理延迟告警（通用入口）
     * @param alarmInfo 告警信息
     */
    void handleDelayAlarm(DelayAlarmInfo alarmInfo);

    /**
     * 立即发送告警
     * @param alarmInfo 告警信息
     */
    void sendAlarmImmediately(DelayAlarmInfo alarmInfo);

    /**
     * 加入延迟告警队列
     * @param alarmInfo 告警信息
     */
    void addToDelayAlarmQueue(DelayAlarmInfo alarmInfo);

    /**
     * 从延迟告警队列移除
     * @param carId 车辆ID
     * @param alarmId 告警类型ID
     * @param machineType 设备型号
     */
    void removeFromDelayAlarmQueue(Long carId, Integer alarmId, Integer machineType);

    /**
     * 获取所有配置了延迟告警的车辆ID列表
     * @param alarmId 告警类型ID（可选）
     * @return 车辆ID列表
     */
    List<Long> getConfiguredCarIds(Integer alarmId);

    /**
     * 单车/批量 延迟告警配置变更
     * @param config 配置信息
     */
    void updateCarAlarmSwitchConfig(CarAlarmSwitchVo config);

    /**
     * 型号延迟告警配置变更
     * @param config 配置信息
     */
    void updateMachineTypeAlarmConfig(MachineTypeReqDto config);

    /**
     * 保存或更新车辆延迟告警配置
     * @param carConfig 车辆配置
     */
    void saveOrUpdateCarConfig(DelayAlarmCarConfig carConfig);

    /**
     * 保存或更新型号延迟告警配置
     * @param typeConfig 型号配置
     */
    void saveOrUpdateTypeConfig(DelayAlarmTypeConfig typeConfig);

    /**
     * 删除车辆延迟告警配置
     * @param carId 车辆ID
     * @param alarmId 告警ID
     */
    void deleteCarConfig(Long carId, Integer alarmId);
    /**
     * 删除车辆延迟告警配置
     * @param carId 车辆ID
     * @param alarmId 告警ID
     */
    void deleteCarConfigByCarId(Long carId);

    /**
     * 删除型号延迟告警配置
     * @param type 设备型号
     * @param alarmId 告警ID
     */
    void deleteTypeConfig(Integer type, Integer alarmId);

    /**
     * 获取所有车辆延迟告警配置
     * @return 所有车辆延迟告警配置列表
     */
    List<DelayAlarmCarConfig> getAllCarConfigs();

    /**
     * 根据告警ID获取相关的车辆延迟告警配置
     * @param alarmId 告警ID
     * @return 车辆延迟告警配置列表
     */
    List<DelayAlarmCarConfig> getCarConfigsByAlarmId(Integer alarmId);

    /**
     * 根据延迟告警类型配置ID获取相关的车辆延迟告警配置
     * @param typeConfigId 延迟告警类型配置ID
     * @return 车辆延迟告警配置列表
     */
    List<DelayAlarmCarConfig> getCarConfigsByTypeConfigId(Long typeConfigId);

    /**
     * 分页获取指定延迟告警类型配置ID的车辆延迟告警配置
     * @param typeConfigId 延迟告警类型配置ID
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 车辆延迟告警配置列表
     */
    List<DelayAlarmCarConfig> getCarConfigsByTypeConfigIdWithPage(Long typeConfigId, int offset, int limit);

    /**
     * 根据车辆ID获取延迟告警配置
     * @param carId 车辆ID
     * @return 车辆延迟告警配置列表
     */
    List<DelayAlarmCarConfig> getCarConfigsByCarId(Long carId);

    /**
     * 批量更新车辆配置
     * @param configs 要更新的配置列表
     */
    void batchUpdateCarConfigs(List<DelayAlarmCarConfig> configs);

    void deleteCarConfigByCarIds(List<Long> existCarIds);
}
