package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarmLog;

/**
 * @author 20438
 * @description 针对表【t_video_machine_alarm_log(视频设备告警事件日志表)】的数据库操作Service
 * @createDate 2025-03-21 14:23:54
 */
public interface VideoMachineAlarmLogService extends IService<VideoMachineAlarmLog> {
    /**
     * 添加
     *
     * @param videoMachineAlarmLog
     */
    void add(VideoMachineAlarmLog videoMachineAlarmLog);

    /**
     * 根据alarmId和类型查询日志
     *
     * @param alarmId 告警ID
     * @return 告警日志
     */
    VideoMachineAlarmLog getByCarIdAndAlarmIdAndLogType(Long carId, String alarmId, Integer logType);
}
