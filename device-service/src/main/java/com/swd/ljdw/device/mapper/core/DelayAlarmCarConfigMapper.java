package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.config.mp.ext.SuperMapper;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmCarConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 车辆延迟告警配置Mapper
 * @author xJh
 * @date 2025/7/1
 **/
@Mapper
@Repository
public interface DelayAlarmCarConfigMapper extends SuperMapper<DelayAlarmCarConfig> {

    /**
     * 根据延迟告警配置ID获取所有关联的车辆
     * @param delayAlarmTypeConfigId 延迟告警配置ID
     * @return 车辆配置列表
     */
    List<DelayAlarmCarConfig> selectByDelayAlarmTypeConfigId(@Param("delayAlarmTypeConfigId") Long delayAlarmTypeConfigId);

    /**
     * 获取所有配置了延迟告警的车辆ID列表
     * @param delayAlarmTypeConfigId 延迟告警配置ID（可选）
     * @return 车辆ID列表
     */
    List<Long> selectConfiguredCarIds(@Param("delayAlarmTypeConfigId") Integer delayAlarmTypeConfigId);

    /**
     * 根据车辆ID和配置ID查询绑定关系
     * @param carId 车辆ID
     * @param delayAlarmTypeConfigId 延迟告警配置ID
     * @return 配置信息
     */
    DelayAlarmCarConfig selectByCarIdAndConfigId(@Param("carId") Long carId, 
                                                 @Param("delayAlarmTypeConfigId") Long delayAlarmTypeConfigId);

    /**
     * 批量获取指定配置的所有车辆信息
     * @param delayAlarmTypeConfigIds 配置ID列表
     * @return 车辆配置列表
     */
    List<DelayAlarmCarConfig> selectByConfigIds(@Param("configIds") List<Long> delayAlarmTypeConfigIds);

    /**
     * 根据车辆ID列表和告警ID获取车辆配置
     * @param carIds 车辆ID列表
     * @param alarmId 告警ID
     * @return 车辆配置列表
     */
    List<DelayAlarmCarConfig> selectByCarIdsAndAlarmId(@Param("carIds") List<Long> carIds, 
                                                       @Param("alarmId") Integer alarmId);

    /**
     * 批量更新车辆配置
     * 使用 foreach 批量更新
     */
    void batchUpdateConfigs(@Param("configs") List<DelayAlarmCarConfig> configs);

    /**
     * 分页获取指定延迟告警配置ID的车辆配置
     * @param delayAlarmTypeConfigId 延迟告警配置ID
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 车辆配置列表
     */
    List<DelayAlarmCarConfig> selectByDelayAlarmTypeConfigIdWithPage(@Param("delayAlarmTypeConfigId") Long delayAlarmTypeConfigId, 
                                                                     @Param("offset") int offset, 
                                                                     @Param("limit") int limit);
} 