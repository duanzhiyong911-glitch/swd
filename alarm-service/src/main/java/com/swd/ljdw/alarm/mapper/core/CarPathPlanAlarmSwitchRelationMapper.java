package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.CarPathPlanAlarmSwitchRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CarPathPlanAlarmSwitchRelationMapper {
    void insertBatch(@Param("pathPlanAlarmSwitchId") Long pathPlanAlarmSwitchId, @Param("carIds") List<Long> carIds);

    void deleteBatch(@Param("pathPlanAlarmSwitchId") Long pathPlanAlarmSwitchId, @Param("carIds") List<Long> carIds);

    void deleteByPathPlanAlarmSwitchId(@Param("pathPlanAlarmSwitchId") Long pathPlanAlarmSwitchId);

    void deleteByPathPlanAlarmSwitchIds(@Param("pathPlanAlarmSwitchIds") List<Long> pathPlanAlarmSwitchIds);

    List<CarPathPlanAlarmSwitchRelation> findByPathPlanAlarmSwitchId(@Param("pathPlanAlarmSwitchId") Long pathPlanAlarmSwitchId);

    List<CarPathPlanAlarmSwitchRelation> findAllByPathPlanAlarmSwitchIds(@Param("pathPlanAlarmSwitchIds") List<Long> pathPlanAlarmSwitchIds);
}
