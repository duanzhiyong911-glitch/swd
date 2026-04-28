package com.swd.ljdw.alarm;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarm;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarmLog;
import com.swd.ljdw.alarm.service.VideoMachineAlarmLogService;
import com.swd.ljdw.alarm.service.VideoMachineAlarmService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.commons.enums.VideoAlarmLogTypeEnum;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;

import static com.swd.ljdw.alarm.service.impl.CarAlarmHandleServiceImpl.ADMIN_ACCOUNT;

@SpringBootTest(classes = AlarmApplication.class)
public class VideoMachineAlarmServiceTest {

    @Autowired
    private VideoMachineAlarmService videoMachineAlarmService;
    @Autowired
    private VideoMachineAlarmLogService videoMachineAlarmLogService;

    @Test
    public void add() {
        Long carId = 102513L;
        Integer alarmType = 21;
        Integer speed = 100;
        Date alarmTime = DateTimeUtil.getUTCDate();
        String alarmId = carId + "#" + DateTimeUtil.DateTimeToString(alarmTime) + "#" + alarmType;

        VideoMachineAlarm videoMachineAlarm = new VideoMachineAlarm();
        videoMachineAlarm.setAlarmId(alarmId);
        videoMachineAlarm.setCarId(carId);
        videoMachineAlarm.setAlarmTime(alarmTime);
        videoMachineAlarm.setPointTime(alarmTime);
        videoMachineAlarm.setAlarmType(alarmType);
        videoMachineAlarm.setDir(200);
        videoMachineAlarm.setLon(112.123456D);
        videoMachineAlarm.setLat(22.123456D);
        videoMachineAlarm.setPointType(1);
        videoMachineAlarm.setSpeed(speed);
        videoMachineAlarm.setHandleStatus(1);
        videoMachineAlarmService.add(videoMachineAlarm);

        VideoMachineAlarmLog videoMachineAlarmLog = new VideoMachineAlarmLog();
        videoMachineAlarmLog.setCarId(carId);
        videoMachineAlarmLog.setAlarmId(alarmId);
        videoMachineAlarmLog.setOperator(ADMIN_ACCOUNT);
        videoMachineAlarmLog.setLogType(VideoAlarmLogTypeEnum.GENERATE_EVENT.getCode());
        videoMachineAlarmLog.setContent(
                new JSONObject()
                        .fluentPut("alarmType", alarmType)
                        .fluentPut("speed", speed)
                        .toJSONString()
        );
        videoMachineAlarmLog.setCreateTime(alarmTime);
        videoMachineAlarmLogService.add(videoMachineAlarmLog);
    }
}
