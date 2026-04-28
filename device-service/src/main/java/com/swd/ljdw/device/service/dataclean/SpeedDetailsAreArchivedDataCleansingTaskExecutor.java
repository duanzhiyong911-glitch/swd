package com.swd.ljdw.device.service.dataclean;

import com.alibaba.fastjson.JSONArray;
import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.commons.constant.MachineAlarmSwitch;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.ISpeedingDetailsRecordService;
import com.swd.ljdw.device.service.PositionService;
import com.swd.ljdw.device.service.impl.RedisServiceImpl;
import com.swd.ljdw.device.util.ACCUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 超速详情归档数据清洗任务执行器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpeedDetailsAreArchivedDataCleansingTaskExecutor {
    private final CarService carService;
    private final ISpeedingDetailsRecordService speedingDetailsRecordService;
    private final RedisServiceImpl redisService;
    private final PositionService positionService;


    /**
     * 处理超速详情归档任务
     *
     * @param task 超速详情归档任务
     */
    public void doSpeedDetailsAreArchived(SpeedDetailsAreArchivedTask task) {
        List<String> activeImei = task.getImeis();
        if (CollectionUtils.isEmpty(activeImei)) {
            log.info("[超速报警详单数据清洗归档任务]没有需要处理的设备IMEI列表");
            return;
        }

        String startTime = task.getStartTime();
        String endTime = task.getEndTime();

        // 获取设备IMEI对应的TerHashId
        Map<String, String> terImeiMap = activeImei.stream()
                .collect(Collectors.toMap(imei -> RedisUtil.getTerHashId(imei), imei -> imei));


        // 批量查询设备报警开关状态及超速报警开关关闭时间缓存
        Map<String, Map<String, String>> hashIdsMap = redisService.getByHashIdsSlave(
                new ArrayList<>(terImeiMap.keySet()),
                Arrays.asList(RedisConstant.REDIS_TER_ALARM)
        );

        // ter.#{imei}:imei
        Map<String, String> validImei = new HashMap<>();
        Map<String, String> validImeioverspeedThreshold = new HashMap<>();
        terImeiMap.forEach((terImei, imei) -> {
            Map<String, String> hashKeyValueMap = hashIdsMap.get(terImei);
            if (hashKeyValueMap == null) {
                log.warn("[超速报警详单数据清洗归档任务]设备IMEI: {} 的Redis缓存信息缺失", imei);
                return;
            }
            String carSwitchesString = hashKeyValueMap.get(RedisConstant.REDIS_TER_ALARM);
            List<CarAlarmSwitch> carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
            String overspeedThreshold = getConfigValue(carAlarmSwitchList);
            // 判断超速阈值是否为null
            if (!StringUtil.isBlank(overspeedThreshold)) {
                validImei.put(terImei, imei);
                validImeioverspeedThreshold.put(imei, overspeedThreshold);
            }
        });

        List<String> validImeiList = new ArrayList<>(validImei.values());
        if (CollectionUtils.isEmpty(validImeiList)){
            return;
        }
        List<CarDto> byImeis = carService.getByImeis(validImeiList);

        // imei:Car
        Map<String, CarDto> imeiCarMap = byImeis.stream()
                .collect(Collectors.toMap(CarDto::getImei, car -> car));

        // 处理每个设备的超速详情归档
        imeiCarMap.forEach((imei, car) -> {
            String overspeedThreshold = validImeioverspeedThreshold.get(imei);
            List<Position> positions = positionService.getByImeiAndTime(imei, startTime, endTime,null);
            List<SpeedingDetailsRecord> speedingDetailsRecords = getSpeedingDetailsRecordList(positions, car, overspeedThreshold);
            if (!CollectionUtils.isEmpty(speedingDetailsRecords)) {
                speedingDetailsRecordService.saveBatch(speedingDetailsRecords);
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }


    private String getConfigValue(List<CarAlarmSwitch> carAlarmSwitchList) {
        if (CollectionUtils.isEmpty(carAlarmSwitchList)) {
            return null;
        }
        for (CarAlarmSwitch alarmSwitch : carAlarmSwitchList) {
            if (alarmSwitch.getType().equals(MachineAlarmSwitch.CAR_ALARM_OVERSPEED)) {
                return alarmSwitch.getValue();
            }
        }
        return null;
    }

    /**
     * 获取超速详单记录
     */
    private List<SpeedingDetailsRecord> getSpeedingDetailsRecordList(List<Position> positions, CarDto car, String overspeedThreshold) {
        if (CollectionUtils.isEmpty(positions)) {
            return Collections.emptyList();
        }

        // 所有超速区间点位集合
        List<List<Position>> overSpeedPositionList = new ArrayList<>();
        // 超速区间点位集合
        List<Position> overspeedList = new ArrayList<>();

        for (Position position : positions) {
            Boolean overSpeed = ACCUtil.getOverSpeed(position.getAlarm());
            if (overSpeed) {
                overspeedList.add(position);
            } else {
                if (CollectionUtils.isEmpty(overspeedList)) {
                    continue;
                }
                if (position.getSpeed() > Double.parseDouble(overspeedThreshold)) {
                    overspeedList.add(position);
                    continue;
                }
                overspeedList.add(position);
                overSpeedPositionList.add(overspeedList);
                overspeedList = new ArrayList<>();
            }
        }

        if (CollectionUtils.isEmpty(overSpeedPositionList) && overSpeedPositionList.size() <= 1) {
            return Collections.emptyList();
        }

        Date createDate = DateTimeUtil.getUTCDate();
        return overSpeedPositionList.stream()
                .map(list -> {
                    Position startPosition = list.get(0);
                    Position endPosition = list.get(list.size() - 1);

                    Integer totalMileage = list.stream().skip(1).mapToInt(Position::getSignalMile).sum();

                    Date startTime = DateTimeUtil.StringToDateTime(startPosition.getPointDt());
                    Date endTime = DateTimeUtil.StringToDateTime(endPosition.getPointDt());

                    // 持续时长
                    Duration duration = Duration.between(startTime.toInstant(), endTime.toInstant());

                    return SpeedingDetailsRecord.builder()
                            .carId(car.getCarId())
                            .imei(car.getImei())
                            .machineName(car.getMachineName())
                            .speedLimit(Double.parseDouble(overspeedThreshold))
                            .startLat(startPosition.getLat())
                            .startLon(startPosition.getLon())
                            .startTime(startTime)
                            .endTime(endTime)
                            .endLat(endPosition.getLat())
                            .endLon(endPosition.getLon())
                            .distance(totalMileage < 0 ? 0 : totalMileage)
                            .duration(duration.getSeconds())
                            .createTime(createDate)
                            .speed(startPosition.getSpeed()).build();
                })
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
