package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.res.BoundCarFenceAlarm;
import com.swd.ljdw.alarm.entity.dto.res.BoundCarInOutFenceAlarm;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceAlarmVo;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceStatisticVo;
import com.swd.ljdw.alarm.entity.po.CarFenceAlarm;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mapper
public interface CarFenceAlarmMapper {

    void deleteByUserIdAndFenceId(@Param("carFenceId") Long carFenceId, @Param("alarmTime") String alarmTime);

    IPage<Long> findCarFenceIdByPage(IPage<CarFenceStatisticVo> page, @Param("params") Map<String, Object> params);

    IPage<CarFenceAlarm> findFenceAlarmsByPage(Page<CarFenceAlarmVo> page, @Param("params")  Map<String, Object> params);

    void batchSave(List<CarFenceAlarm> saveFenceAlarms);

    Long countFenceAlarmsJoinFence(Map<String,Object> params);

    List<CarFenceAlarmVo> findFenceAlarmsJoinFenceByPage(Map<String,Object> params);

    void updateExperienceAccountAlarmTime(@Param("alarmTime") String time,
                                          @Param("startId") Long carFenceAlarmStartId,
                                          @Param("endId") Long carFenceAlarmEndId);

    List<BoundCarFenceAlarm> getBoundCarFenceAlarms (@Param("params") Map<String, Object> params);

    List<BoundCarFenceAlarm> getBatchBoundCarFenceAlarms (@Param("params") Map<String, Object> params);
}
