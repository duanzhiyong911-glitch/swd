package com.swd.ljdw.alarm.service;

import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchDto;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchEditBatchByCarIdsDto;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchEditBatchDto;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchVo;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/3
 */
public interface CarAlarmSwitchService {
    /**
     * 根据车辆id查询
     *
     * @param carId 车辆id
     * @return 车辆告警开关列表
     */
    List<CarAlarmSwitchVo> getByCarId(Long carId);

    /**
     * 增改车辆平台告警开关
     * @param carAlarmSwitch 车辆平台告警开关
     * @param lang 语言
     */
    void insertOrUpdate(CarAlarmSwitchDto carAlarmSwitch, String lang);

    /**
     * 根据车辆id和类型查询
     * @param carId 车辆id
     * @param type 类型
     * @return 车辆告警开关
     */
    CarAlarmSwitch getByCarIdAndType(Long carId, Integer type);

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

    void edit(CarAlarmSwitchDto carAlarmSwitchDto);

    void editBatch(CarAlarmSwitchEditBatchDto carAlarmSwitchEditBatchDto);

    void editBatchByCarIds(CarAlarmSwitchEditBatchByCarIdsDto carAlarmSwitchEditBatchByCarIdsDto);

    List<CarAlarmSwitchVo> getByTypeAndCarIds(List<Long> carIds, Integer type);

    boolean checkValueIsTimeList(String value, String lang);

	void modifyDriverSwitch (Long carId);
}
