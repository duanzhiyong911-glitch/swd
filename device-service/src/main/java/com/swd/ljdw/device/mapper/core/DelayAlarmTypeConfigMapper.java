package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.config.mp.ext.SuperMapper;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmTypeConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 延迟告警类型配置Mapper
 * @author xJh
 * @date 2025/7/1
 **/
@Mapper
public interface DelayAlarmTypeConfigMapper extends SuperMapper<DelayAlarmTypeConfig> {

    /**
     * 获取所有启用的告警类型ID
     */
    List<Integer> selectDistinctAlarmIds();

    /**
     * 获取指定告警类型启用的设备型号列表
     */
    List<Integer> selectEnabledTypes(@Param("alarmId") Integer alarmId);

    /**
     * 根据告警ID和型号查询配置
     * @param alarmId 告警类型ID
     * @param type 设备型号
     * @return 配置信息
     */
    DelayAlarmTypeConfig selectByAlarmIdAndType(@Param("alarmId") Integer alarmId, @Param("type") Integer type);



} 