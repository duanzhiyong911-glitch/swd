package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarm;

/**
 * @author 20438
 * @description 针对表【t_video_machine_alarm(视频设备告警事件表)】的数据库操作Service
 * @createDate 2025-03-17 11:45:07
 */
public interface VideoMachineAlarmService extends IService<VideoMachineAlarm> {
    /**
     * 添加
     *
     * @param videoMachineAlarm
     */
    void add(VideoMachineAlarm videoMachineAlarm);

    void videoMachineAlarmDataCleansing(String startTime, String endTime);

}
