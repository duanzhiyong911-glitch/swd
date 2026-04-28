package com.swd.ljdw.alarm.mapper.sharding;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarmLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author 20438
 * @description 针对表【t_video_machine_alarm_log(视频设备告警事件日志表)】的数据库操作Mapper
 * @createDate 2025-03-21 14:23:54
 */
public interface VideoMachineAlarmLogDao extends BaseMapper<VideoMachineAlarmLog> {

    void add(VideoMachineAlarmLog videoMachineAlarmLog);

    List<VideoMachineAlarmLog> getByCarIdAndAlarmId(@Param("carId") Long carId, @Param("alarmId") String alarmId);

    List<VideoMachineAlarmLog> getByCarIdAndAlarmIdAndLogType(@Param("carId") Long carId, @Param("alarmId") String alarmId, @Param("logType") Integer logType);

    VideoMachineAlarmLog getLastHandleByCarIdAndAlarmId(@Param("carId") Long carId, @Param("alarmId") String alarmId);

    void batchInsert(@Param("entities") List<VideoMachineAlarmLog> entities);

}




