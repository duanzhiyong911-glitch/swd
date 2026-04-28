package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchVo;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/8/3
 */
@Mapper
public interface CarAlarmSwitchMapper {
    /**
     * 根据车辆id查询
     * @param carId 车辆id
     * @return 车辆告警开关列表
     */
    List<CarAlarmSwitch> getByCarId(Long carId);

    /**
     * 根据车辆id和类型查询
     * @param params 车辆id和类型
     * @return 车辆告警开关列表
     */
    CarAlarmSwitch getByCarIdAndType(Map<String,Object> params);

    /**
     * 添加
     * @param carAlarmSwitch 车辆告警开关列表
     */
    void insert(CarAlarmSwitch carAlarmSwitch);

    /**
     * 更新
     * @param carAlarmSwitch 车辆告警开关列表
     */
    void update(CarAlarmSwitch carAlarmSwitch);

    List<CarAlarmSwitchVo> getByTypeAndCarIds(Map<String, Object> params);

    List<CarAlarmSwitch> listCarAlarmSwitch (@Param("params") Map<String, Object> params);
}
