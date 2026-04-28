package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.DrivingAlarmStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/2
 */
@Mapper
public interface DrivingAlarmStatisticsMapper {
    void insertBatch(List<DrivingAlarmStatistics> drivingAlarmStatisticsList);

    List<DrivingAlarmStatistics> getByCars(@Param("carIds") List<Long> carIds, @Param("startTime") String startTime, @Param("endTime") String endTime);

    void updateExperienceAccountTime();
}
