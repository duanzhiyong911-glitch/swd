package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.res.BoundCarInOutFenceAlarm;
import com.swd.ljdw.alarm.entity.dto.res.CarInOutFenceAlarmVo;
import com.swd.ljdw.alarm.entity.po.CarInOutFenceAlarm;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CarInOutFenceAlarmMapper {

    List<CarInOutFenceAlarm> findInterval(Map<String,Object> param);

    Long countInOutFenceAlarms(Map<String,Object> param);

    IPage<CarInOutFenceAlarm> findInOutFenceByPage(Page<CarInOutFenceAlarmVo> page, @Param("params") Map<String,Object> param);

    IPage<CarInOutFenceAlarm> findInOutFenceByPageAndImeiList(Page<CarInOutFenceAlarmVo> page, @Param("params") Map<String,Object> param);

    Long countCarFinanceInOutFenceAlarms(Map<String, Object> param);

    IPage<CarInOutFenceAlarm> findCarFinanceInOutFenceByPage(Page<CarInOutFenceAlarmVo> page, @Param("params") Map<String,Object> param);

    CarInOutFenceAlarm findLastAlarm(Map<String, Object> params);

    void batchSave(List<CarInOutFenceAlarm> saveAlarms);

    void batchUpdate(List<CarInOutFenceAlarm> updateAlarms);

    void updateExperienceAccountTime(@Param("startId") long startId, @Param("endId") long endId);

	List<BoundCarInOutFenceAlarm> getCarInOutFenceAlarms (@Param("params") Map<String, Object> params);

    List<BoundCarInOutFenceAlarm> getBatchCarInOutFenceAlarms (@Param("params") Map<String, Object> params);
}
