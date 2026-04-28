package com.swd.ljdw.alarm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarmLog;
import com.swd.ljdw.alarm.mapper.sharding.VideoMachineAlarmLogDao;
import com.swd.ljdw.alarm.service.VideoMachineAlarmLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author 20438
 * @description 针对表【t_video_machine_alarm_log(视频设备告警事件日志表)】的数据库操作Service实现
 * @createDate 2025-03-21 14:23:54
 */
@Service
public class VideoMachineAlarmLogServiceImpl extends ServiceImpl<VideoMachineAlarmLogDao, VideoMachineAlarmLog>
        implements VideoMachineAlarmLogService {

    @Autowired
    private VideoMachineAlarmLogDao videoMachineAlarmLogDao;

    @Override
    public void add(VideoMachineAlarmLog videoMachineAlarmLog) {
        videoMachineAlarmLogDao.add(videoMachineAlarmLog);
    }

    @Override
    public VideoMachineAlarmLog getByCarIdAndAlarmIdAndLogType(Long carId, String alarmId, Integer logType) {
        return videoMachineAlarmLogDao.getByCarIdAndAlarmIdAndLogType(carId, alarmId, logType).stream()
                .findFirst()
                .orElse(null);
    }
}




