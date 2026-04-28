package com.swd.ljdw.alarm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarm;
import com.swd.ljdw.alarm.entity.dto.VideoMachineAlarmTaskDto;
import com.swd.ljdw.alarm.feign.CarService;
import com.swd.ljdw.alarm.mapper.sharding.VideoMachineAlarmDao;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.service.VideoMachineAlarmService;
import com.swd.ljdw.alarm.util.TimeRangeCuttingUtils;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.api.CarDto;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.UserConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @author 20438
 * @description 针对表【t_video_machine_alarm(视频设备告警事件表)】的数据库操作Service实现
 * @createDate 2025-03-17 11:45:07
 */
@Service
@Slf4j
public class VideoMachineAlarmServiceImpl extends ServiceImpl<VideoMachineAlarmDao, VideoMachineAlarm>
        implements VideoMachineAlarmService {

    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private VideoMachineAlarmDao videoMachineAlarmDao;
    @Autowired
    private CarService carService;

    private static final String EXPERIENCE_VIDEO_MACHINE_PREFIX = "969330009810";
    @Override
    public void add(VideoMachineAlarm videoMachineAlarm) {
        videoMachineAlarmDao.add(videoMachineAlarm);
    }

    @Override
    public void videoMachineAlarmDataCleansing(String startTime, String endTime) {
        VideoMachineAlarmTaskDto task = new VideoMachineAlarmTaskDto();
        Integer count = carService.getCarIdsByMachineTypesCount(MachineTypeID.VIDEO_ALARM_MACHINE_IDS);
        if (count == null || count <= 0) {
            log.info("[视频设备报警]数据清洗任务没有需要处理的设备carId列表");
            return;
        }

        List<TimeRangeCuttingUtils.TimeRange> timeRanges = TimeRangeCuttingUtils.splitTimeByDays(startTime, endTime, 30);
        int batchSize = UserConstant.MAX_COUNT;
        for (int offset = 0; offset < count; offset += batchSize) {
            List<RemoteCarResDto> carResDto = carService.getCarIdsByMachineTypes(MachineTypeID.VIDEO_ALARM_MACHINE_IDS, offset, batchSize);
            List<Long> carIds = carResDto.stream()
                    .filter(car -> !car.getImei().equals(EXPERIENCE_VIDEO_MACHINE_PREFIX))
                    .map(RemoteCarResDto::getCarId)
                    .collect(Collectors.toList());

            if (carIds.isEmpty()) continue;

            timeRanges.forEach(item -> {
                task.setStartTime(item.getStart());
                task.setEndTime(item.getEnd());
                task.setCarIds(carIds);
                mqProducer.sendVideoMachineAlarmDataCleansQueue(task);
            });
        }
    }

}
