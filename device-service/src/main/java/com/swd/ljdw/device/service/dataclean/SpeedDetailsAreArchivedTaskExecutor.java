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
import com.swd.ljdw.device.util.ExDataUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 超速详情归档任务执行器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpeedDetailsAreArchivedTaskExecutor {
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
            log.info("[超速报警详单归档任务]没有需要处理的设备IMEI列表");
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
                Arrays.asList(RedisConstant.REDIS_TER_ALARM, RedisConstant.OVERSPEED_ALARM_SWITCH_OFF_TIME)
        );

        // ter.#{imei}:imei
        Map<String, String> validImei = new HashMap<>();
        terImeiMap.forEach((terImei, imei) -> {
            Map<String, String> hashKeyValueMap = hashIdsMap.get(terImei);
            if (hashKeyValueMap == null) {
                log.debug("[超速报警详单归档任务]设备IMEI: {} 的Redis缓存信息缺失", imei);
                return;
            }
            if (isOverspeedSwitchOpen(hashKeyValueMap)) {
                validImei.put(terImei, imei);
            }
        });

        List<String> validImeis = new ArrayList<>(validImei.values());
        if (CollectionUtils.isEmpty(validImeis)){
            return;
        }
        List<CarDto> byImeis = carService.getByImeis(validImeis);

        // imei:Car
        Map<String, CarDto> imeiCarMap = byImeis.stream()
                .collect(Collectors.toMap(CarDto::getImei, car -> car));

        // 处理每个设备的超速详情归档
        imeiCarMap.forEach((imei, car) -> {
            List<Position> positions = positionService.getByImeiAndTime(imei, startTime, endTime,null);
            List<SpeedingDetailsRecord> speedingDetailsRecords = getSpeedingDetailsRecordList(positions, car);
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

    /**
     * 判断设备是否开启超速报警
     */
    private boolean isOverspeedSwitchOpen(Map<String, String> hashKeyValueMap) {
        String carSwitchesString = hashKeyValueMap.get(RedisConstant.REDIS_TER_ALARM);
        if (StringUtil.isBlank(carSwitchesString)) {
            return false;
        }

        List<CarAlarmSwitch> carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
        boolean overspeedSwitchIsOpen = carAlarmSwitchList.stream()
                .anyMatch(alarmSwitch -> Objects.equals(alarmSwitch.getType(), MachineAlarmSwitch.CAR_ALARM_OVERSPEED)
                        && Boolean.TRUE.equals(alarmSwitch.getIsOpen()));

        // 24小时内是否关闭超速报警
        if (!overspeedSwitchIsOpen) {
            String overspeedAlarmSwitchOffTimeStr = hashKeyValueMap.get(RedisConstant.OVERSPEED_ALARM_SWITCH_OFF_TIME);
            if (StringUtil.isNotBlank(overspeedAlarmSwitchOffTimeStr)) {
                Long overspeedAlarmSwitchOffTime = Long.parseLong(overspeedAlarmSwitchOffTimeStr);
                Long utcTimestamp = DateTimeUtil.getUTCTimestamp();
                if (DateTimeUtil.isTimeDifferenceGreaterThan24Hours(overspeedAlarmSwitchOffTime, utcTimestamp)) {
                    return false;
                } else {
                    return true;
                }
            }
        }
        return overspeedSwitchIsOpen;
    }

    /**
     * 获取超速详单记录
     */
    private List<SpeedingDetailsRecord> getSpeedingDetailsRecordList(List<Position> positions, CarDto car) {
        if (CollectionUtils.isEmpty(positions)) {
            return Collections.emptyList();
        }

        // 所有超速区间点位集合
        List<List<Position>> overSpeedPositionList = new ArrayList<>();
        // 超速区间点位集合
        List<Position> overspeedList = new ArrayList<>();

        for (Position position : positions) {
            // 超速报警阈值
            String overspeedThreshold = ExDataUtil.getKeyValue(position.getExData(), RedisConstant.OVERSPEED_SWITCH_THRESHOLD);
            // 超速报警开关
            String overspeedSwitch = ExDataUtil.getKeyValue(position.getExData(), RedisConstant.OVERSPEED_SWITCH);
            if (StringUtil.isNotBlank(overspeedSwitch) && StringUtil.isNotBlank(overspeedThreshold)) {
                overspeedList.add(position);
                continue;
            }
            if (!CollectionUtils.isEmpty(overspeedList)) {
                overspeedList.add(position);
                overSpeedPositionList.add(overspeedList);
                overspeedList = new ArrayList<>();
            }
        }

        if (CollectionUtils.isEmpty(overSpeedPositionList) && overSpeedPositionList.size() <=1){
            return Collections.emptyList();
        }

        Date createDate = DateTimeUtil.getUTCDate();
        return overSpeedPositionList.stream()
                .map(list -> {
                    Position startPosition = list.get(0);
                    Position endPosition = list.get(list.size() - 1);

                    Integer totalMileage = list.stream().skip(1).mapToInt(Position::getSignalMile).sum();
                    // 超速报警阈值
                    String overspeedThreshold = ExDataUtil.getKeyValue(startPosition.getExData(), RedisConstant.OVERSPEED_SWITCH_THRESHOLD);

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
