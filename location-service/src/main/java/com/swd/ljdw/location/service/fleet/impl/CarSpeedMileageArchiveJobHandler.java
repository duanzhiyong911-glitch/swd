package com.swd.ljdw.location.service.fleet.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.EntType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.constant.FleetTeamSpeedIntervalConstant;
import com.swd.ljdw.location.constant.FleetTeamSpeedIntervalEnum;
import com.swd.ljdw.location.entity.po.CarSpeedMileageArchive;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.feign.service.EnterpriseService;
import com.swd.ljdw.location.feign.service.UserService;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.service.fleet.CarSpeedMileageArchiveService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CarSpeedMileageArchiveJobHandler {

    @Autowired
    private PositionService positionService;
    @Autowired
    private CarSpeedMileageArchiveService carSpeedMileageArchiveService;
    @Autowired
    private CarService carService;
    @Autowired
    private UserService userService;
    @Autowired
    private EnterpriseService enterpriseService;

    public void handleCarSpeedMileageArchive(String yesterday) {
        int count = 0;
        List<RemoteEnterprise> enterpriseList = enterpriseService.getEnterpriseByEntType(EntType.GOVERNMENT_ENTERPRISE.getValue());
        if (CollectionUtils.isEmpty(enterpriseList)){
            return;
        }
        List<Long> entIdList = enterpriseList.stream().map(RemoteEnterprise::getEntId).collect(Collectors.toList());
        statCarSpeedMileageArchive(entIdList, yesterday);
        log.info("手动执行-车队-速度与里程归档任务！影响用户数量：{}", count);
    }


    private void statCarSpeedMileageArchive(List<Long> entIdList, String yesterday) {
        if (CollUtil.isEmpty(entIdList)) {
            return;
        }
        for (Long entId : entIdList) {
            Integer activeCarCount = carService.getActiveCountByEntId(entId);
            if (activeCarCount < BatchLimitConstant.MAX_COUNT_1000) {
                List<CarDto> cars = carService.getActiveByEntId(entId, 1, activeCarCount);
                processCarSpeedMileageStat(cars, yesterday);
            } else {
                //分批处理
                int times = activeCarCount/BatchLimitConstant.MAX_COUNT_1000 + 1;
                for (int i = 1; i <= times; i++) {
                    List<CarDto> cars = carService.getActiveByEntId(entId, i, BatchLimitConstant.MAX_COUNT_1000);
                    processCarSpeedMileageStat(cars, yesterday);
                }
            }
        }
    }


    private void processCarSpeedMileageStat(List<CarDto> cars, String yesterday) {
        if (CollUtil.isEmpty(cars)) {
            return;
        }
        String nowTime = DateTimeUtil.getNowTime();
        Date nowDateTime = DateTimeUtil.stringToDateTime(nowTime);
        yesterday = StrUtil.isBlank(yesterday) ? DateTimeUtil.addDays(nowTime, -1) : yesterday;
        yesterday = yesterday.substring(0, 10);
        Date statStartTime = DateTimeUtil.stringToDateTime(yesterday + " 00:00:00");
        Date statEndTime = DateTimeUtil.stringToDateTime(yesterday + " 23:59:59");
        for (CarDto car : cars) {
            // 获取点位数据
            List<Position> positions = positionService.gainFilterPosition(yesterday + " 00:00:00", yesterday + " 23:59:59" , car);
            // 按速度区间切分点位计算里程
            Map<Integer, Integer> speedMileagesMap = splitSpeedMileages(positions);
            List<CarSpeedMileageArchive> archiveList = new ArrayList<>();
            for (Map.Entry<Integer, Integer> speedMileages : speedMileagesMap.entrySet()) {
                CarSpeedMileageArchive archive = new CarSpeedMileageArchive();
                archive.setType(speedMileages.getKey());
                archive.setStartTime(statStartTime);
                archive.setEndTime(statEndTime);
                archive.setImei(car.getImei());
                archive.setCarId(car.getCarId());
                archive.setMileage(String.valueOf(speedMileages.getValue()));
                archive.setCreateTime(statStartTime);
                archiveList.add(archive);
            }
            carSpeedMileageArchiveService.saveBatch(archiveList);
            log.info("车队-速度与里程归档，imei={}，归档数据={}", car.getImei(), archiveList);
        }
    }

    private Map<Integer, Integer> splitSpeedMileages(List<Position> positions) {
        Map<Integer, Integer> speedMileagesMap = new HashMap<>(4);
        // 数据初始化
        speedMileagesMap.put(FleetTeamSpeedIntervalConstant.INTERVAL_ZERO_TO_FORTY, 0);
        speedMileagesMap.put(FleetTeamSpeedIntervalConstant.INTERVAL_FORTY_TO_SIXTY, 0);
        speedMileagesMap.put(FleetTeamSpeedIntervalConstant.INTERVAL_SIXTY_TO_EIGHTY, 0);
        speedMileagesMap.put(FleetTeamSpeedIntervalConstant.INTERVAL_EIGHTY_TO_MAX, 0);
        if (CollUtil.isEmpty(positions)) {
            return speedMileagesMap;
        }
        for (int i = 0; i < positions.size(); i++) {
            Position curPos = positions.get(i);
            Integer speed = curPos.getSpeed();
            Integer speedInterval = FleetTeamSpeedIntervalEnum.getSpeedInterval(speed);
            Integer mileage = speedMileagesMap.get(speedInterval);
            mileage = mileage + curPos.getSignalMile();
            speedMileagesMap.put(speedInterval, mileage);
        }
        return speedMileagesMap;
    }



}
