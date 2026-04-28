package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.constant.HandleStatusConstant;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarm;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarmLog;
import com.swd.ljdw.alarm.entity.dto.mq.VideoMachineAlarmTask;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.enums.AlarmEventHandleLogTypeEnum;
import com.swd.ljdw.alarm.service.MachineAlarmService;
import com.swd.ljdw.alarm.service.VideoMachineAlarmLogService;
import com.swd.ljdw.alarm.service.VideoMachineAlarmService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.commons.enums.VideoAlarmLogTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.swd.ljdw.alarm.service.impl.CarAlarmHandleServiceImpl.ADMIN_ACCOUNT;

/**
 * @author 20438
 */
@Slf4j
@Component
public class VideoMachineAlarmTaskExecutor {

    @Autowired
    private MachineAlarmService machineAlarmService;
    @Autowired
    private VideoMachineAlarmService videoMachineAlarmService;
    @Autowired
    private VideoMachineAlarmLogService videoMachineAlarmLogService;

    public void doDataCleansing(VideoMachineAlarmTask task) {
        List<Long> carIds = task.getCarIds();
        if (CollectionUtils.isEmpty(carIds)) {
            log.info("[视频设备报警]数据清洗任务没有需要处理的设备carId列表");
            return;
        }

        String startTime = task.getStartTime();
        String endTime = task.getEndTime();
        //把历史3个月的machineAlarm数据清洗到videoMachineAlarm表中
        for (Long carId : carIds) {
            List<MachineAlarm> machineAlarmList = machineAlarmService.getByCarIdAndTime(carId, startTime, endTime);
            if (CollectionUtils.isEmpty(machineAlarmList)) {
                continue;
            }

            List<VideoMachineAlarm> videoMachineAlarms = new ArrayList<>();
            List<VideoMachineAlarmLog> videoMachineAlarmLogs = new ArrayList<>();

            // 处理报警数据
            for (MachineAlarm machineAlarm : machineAlarmList) {
                Integer alarmType = machineAlarm.getAlarmType();
                VideoMachineAlarm videoMachineAlarm = buildVideoMachineAlarm(machineAlarm, alarmType);
                VideoMachineAlarmLog videoMachineAlarmLog = buildVideoMachineAlarmLog(machineAlarm, videoMachineAlarm.getAlarmId(), alarmType);

                videoMachineAlarms.add(videoMachineAlarm);
                videoMachineAlarmLogs.add(videoMachineAlarmLog);
            }

            videoMachineAlarmService.saveOrUpdateBatch(videoMachineAlarms);

            for (VideoMachineAlarmLog log : videoMachineAlarmLogs) {
                VideoMachineAlarmLog existingLog = videoMachineAlarmLogService.getByCarIdAndAlarmIdAndLogType(log.getCarId(), log.getAlarmId(), AlarmEventHandleLogTypeEnum.GENERATE_EVENT.getType());
                if (existingLog == null) {
                    videoMachineAlarmLogService.save(log);
                }
            }
        }
    }

    private VideoMachineAlarm buildVideoMachineAlarm(MachineAlarm machineAlarm, Integer alarmType) {
        Date alarmTime = machineAlarm.getAlarmTime();
        String utcTime = DateTimeUtil.DateTimeToString(alarmTime);
        String alarmId = machineAlarm.getCarId() + "#" + utcTime + "#" + alarmType;

        VideoMachineAlarm videoMachineAlarm = new VideoMachineAlarm();
        videoMachineAlarm.setAlarmId(alarmId);
        videoMachineAlarm.setAlarmTime(alarmTime);
        videoMachineAlarm.setPointTime(alarmTime);
        videoMachineAlarm.setHandleStatus(HandleStatusConstant.UNPROCESSED);

        BeanUtils.copyProperties(machineAlarm, videoMachineAlarm);

        return videoMachineAlarm;
    }

    private VideoMachineAlarmLog buildVideoMachineAlarmLog(MachineAlarm machineAlarm, String alarmId, Integer alarmType) {
        Date alarmTime = machineAlarm.getAlarmTime();

        VideoMachineAlarmLog log = new VideoMachineAlarmLog();
        log.setCarId(machineAlarm.getCarId());
        log.setAlarmId(alarmId);
        log.setOperator(ADMIN_ACCOUNT);
        log.setLogType(VideoAlarmLogTypeEnum.GENERATE_EVENT.getCode());
        log.setContent(
                new JSONObject()
                        .fluentPut("alarmType", alarmType)
                        .fluentPut("speed", machineAlarm.getSpeed())
                        .toJSONString()
        );
        log.setCreateTime(alarmTime);

        return log;
    }
}
