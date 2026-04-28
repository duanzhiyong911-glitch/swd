package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.entity.po.GenVideoAlarm;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarm;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarmLog;
import com.swd.ljdw.alarm.mapper.core.GenVideoAlarmMapper;
import com.swd.ljdw.alarm.mapper.core.MachineAlarmMapper;
import com.swd.ljdw.alarm.service.GenEventCenterService;
import com.swd.ljdw.alarm.service.VideoMachineAlarmLogService;
import com.swd.ljdw.alarm.service.VideoMachineAlarmService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.pojo.device.RemoteCarImeiReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.commons.enums.VideoAlarmLogTypeEnum;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/4/17
 */
@Slf4j
@Service
public class GenEventCenterServiceImpl implements GenEventCenterService {

    public static final String DATE_PATTERN = "yyyy-MM-dd";

    public static final String TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private static final List<String> EXPERIENCE_V6 = Lists.newArrayList();

    private static final List<String> EXPERIENCE_V7 = Lists.newArrayList();

    private static final List<String> EXPERIENCE_V7_PRO = Lists.newArrayList();

    @Autowired
    private MachineAlarmMapper machineAlarmMapper;
    @Autowired
    private GenVideoAlarmMapper genVideoAlarmMapper;

    @Autowired
    private VideoMachineAlarmService videoMachineAlarmService;
    @Autowired
    private VideoMachineAlarmLogService videoMachineAlarmLogService;

    @Autowired
    private RemoteCarService remoteCarService;

    static {
        EXPERIENCE_V6.add("969330009810201");
        EXPERIENCE_V6.add("969330009810202");
        EXPERIENCE_V6.add("969330009810203");
        EXPERIENCE_V6.add("969330009810204");
        EXPERIENCE_V6.add("969330009810205");
        EXPERIENCE_V6.add("969330009810206");
        EXPERIENCE_V6.add("969330009810207");
//        EXPERIENCE_V7.add("969330009810401");
//        EXPERIENCE_V7.add("969330009810402");
//        EXPERIENCE_V7.add("969330009810403");
//        EXPERIENCE_V7.add("969330009810404");
//        EXPERIENCE_V7.add("969330009810405");
//        EXPERIENCE_V7.add("969330009810406");
//        EXPERIENCE_V7.add("969330009810407");
        EXPERIENCE_V7_PRO.add("969330009810601");
        EXPERIENCE_V7_PRO.add("969330009810602");
        EXPERIENCE_V7_PRO.add("969330009810603");
        EXPERIENCE_V7_PRO.add("969330009810604");
        EXPERIENCE_V7_PRO.add("969330009810605");
        EXPERIENCE_V7_PRO.add("969330009810606");
        EXPERIENCE_V7_PRO.add("969330009810607");
    }

    @Override
    public void gen() {
        try {
            List<GenVideoAlarm> genVideoAlarms = genVideoAlarmMapper.queryAll();
            if (CollectionUtils.isEmpty(genVideoAlarms)) {
                log.info("体验账号事件中心数据源 t_gen_video_alarm 没有数据，无法制造数据");
                return;
            }

            JsonResult<List<RemoteCarResDto>> remoteCarResp = remoteCarService.queryByImeiBatch(new RemoteCarImeiReqDto(EXPERIENCE_V6));
            if (CollectionUtils.isEmpty(remoteCarResp.getData())) {
                log.info("体验账号事件中心没有V6设备，无法制造数据");
                return;
            }

            String utcNowDate = DateFormatUtils.format(DateTimeUtil.getUTCNowTimeDate(), DATE_PATTERN);
            List<MachineAlarm> machineAlarms = remoteCarResp.getData().stream()
                    .map(v -> genVideoAlarm(genVideoAlarms, utcNowDate, v))
                    .collect(Collectors.toList());
            machineAlarms.forEach(v -> machineAlarmMapper.add(v));
        } catch (Exception e) {
            log.error("生成事件中心体验账号数据时发生异常", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void genV2() {
        try {
            List<GenVideoAlarm> genVideoAlarms = genVideoAlarmMapper.queryAllV2();
            if (CollectionUtils.isEmpty(genVideoAlarms)) {
                return;
            }
            List<String> experienceVideos = new ArrayList<>();
            experienceVideos.addAll(EXPERIENCE_V6);
            experienceVideos.addAll(EXPERIENCE_V7);
            experienceVideos.addAll(EXPERIENCE_V7_PRO);
            List<RemoteCarResDto> cars = remoteCarService.queryByImeiBatch(new RemoteCarImeiReqDto(experienceVideos)).getData();
            if (CollectionUtils.isEmpty(cars)) {
                return;
            }

            List<VideoMachineAlarm> alarmEntities = Lists.newArrayList();
            List<VideoMachineAlarmLog> alarmLogEntities = Lists.newArrayList();
            String utcNowDate = DateFormatUtils.format(DateTimeUtil.getUTCNowTimeDate(), DATE_PATTERN);
            String dateStr = utcNowDate + " 12:00:00";
            Date date = DateTimeUtil.parseDate(dateStr, TIME_PATTERN);
            // 根据数据源记录数量造对应数量的告警（初始版本 34 条记录）
            for (int i = 0; i < genVideoAlarms.size(); i++) {
                VideoMachineAlarm videoMachineAlarm = genVideoAlarmV2(date, dateStr, genVideoAlarms.get(i), cars.get(i % cars.size()));
                alarmEntities.add(videoMachineAlarm);
                alarmLogEntities.add(genVideoAlarmLog(videoMachineAlarm.getAlarmId(), genVideoAlarms.get(i), cars.get(i % cars.size())));
            }
            videoMachineAlarmService.saveBatch(alarmEntities);
            videoMachineAlarmLogService.saveBatch(alarmLogEntities);
        } catch (Exception e) {
            log.error("生成新事件中心体验账号数据时发生异常", e);
        }
    }

    private VideoMachineAlarmLog genVideoAlarmLog(String alarmId, GenVideoAlarm genVideoAlarm, RemoteCarResDto car) {
        VideoMachineAlarmLog alarmLogEntity = new VideoMachineAlarmLog();
        alarmLogEntity.setAlarmId(alarmId);
        alarmLogEntity.setCarId(car.getCarId());
        alarmLogEntity.setLogType(VideoAlarmLogTypeEnum.GENERATE_EVENT.getCode());
        alarmLogEntity.setOperator("1");
        alarmLogEntity.setLogType(VideoAlarmLogTypeEnum.GENERATE_EVENT.getCode());
        alarmLogEntity.setContent(
                new JSONObject()
                        .fluentPut("alarmType", genVideoAlarm.getAlarmType())
                        .fluentPut("speed", genVideoAlarm.getSpeed())
                        .toJSONString()
        );
        return alarmLogEntity;
    }

    private VideoMachineAlarm genVideoAlarmV2(Date date, String dateStr, GenVideoAlarm genVideoAlarm, RemoteCarResDto car) {
        VideoMachineAlarm alarmEntity = new VideoMachineAlarm();
        BeanUtils.copyProperties(genVideoAlarm, alarmEntity);
        alarmEntity.setAlarmId(buildAlarmId(genVideoAlarm.getAlarmType(), car.getCarId()));
        alarmEntity.setCarId(car.getCarId());
        alarmEntity.setAlarmTime(date);
        alarmEntity.setPointTime(date);
        alarmEntity.setHandleStatus(1);
        return alarmEntity;
    }

    private String buildAlarmId(Integer alarmType, Long carId) {
        return carId + "#" + UUID.randomUUID().toString().substring(0, 19) + "#" + alarmType;
    }

    private MachineAlarm genVideoAlarm(List<GenVideoAlarm> genVideoAlarms, String utcNowDate, RemoteCarResDto car) {
        GenVideoAlarm genVideoAlarm = genVideoAlarms.get(new Random().nextInt(genVideoAlarms.size()));
        MachineAlarm machineAlarm = new MachineAlarm();
        BeanUtils.copyProperties(genVideoAlarm, machineAlarm);
        machineAlarm.setCarId(car.getCarId());
        Date date = randomAlarmTime(utcNowDate);
        machineAlarm.setAlarmTime(date);
        machineAlarm.setPointTime(date);
        machineAlarm.setStaTime(DateUtils.truncate(date, Calendar.HOUR));
        return machineAlarm;
    }

    private Date randomAlarmTime(String utcNowDate) {
        String hour = StringUtils.leftPad(String.valueOf(new Random().nextInt(24)), 2, "0");
        String minute = StringUtils.leftPad(String.valueOf(new Random().nextInt(60)), 2, "0");
        String second = StringUtils.leftPad(String.valueOf(new Random().nextInt(60)), 2, "0");
        String time = utcNowDate + StringUtils.SPACE + hour + ":" + minute + ":" + second;
        return DateTimeUtil.parseDate(time, TIME_PATTERN);
    }

}
