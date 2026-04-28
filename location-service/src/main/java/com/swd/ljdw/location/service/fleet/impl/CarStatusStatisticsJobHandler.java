package com.swd.ljdw.location.service.fleet.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.pojo.device.RemoteFleetCarSta;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.constant.FleetStateTypeEnum;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.location.entity.dto.third.Coordinate;
import com.swd.ljdw.location.entity.fleet.FleetStatusStatisticsDto;
import com.swd.ljdw.location.entity.po.CarStatusStatisticsReport;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.feign.service.DepartmentService;
import com.swd.ljdw.location.feign.service.EnterpriseService;
import com.swd.ljdw.location.service.CalibrateService;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.service.fleet.CarStatusStatisticsReportService;
import com.swd.ljdw.location.util.ACCUtil;
import com.swd.ljdw.location.util.DistanceStaUtil;
import com.swd.ljdw.location.util.ExDataUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 状态统计
 * </p>
 *
 * @author ch
 * @since 2024-06-21
 */
@Slf4j
@Component
public class CarStatusStatisticsJobHandler {
    @Autowired
    private CarService carService;
    @Autowired
    private CalibrateService calibrateService;

    @Autowired
    private PositionService positionService;

    @Autowired
    private CarStatusStatisticsReportService carStatusStatisticsReportService;

    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private EnterpriseService enterpriseService;
    /**
     * 2小时
     */
    private static final long DING_MAX_SECOND = 2 * 60 * 60 * 1000;

    /**
     * 统计
     *
     * @param positions
     * @param car
     */
    public List<CarStatusStatisticsReport> doCarStatusStatistics(List<Position> positions, CarDto car, FleetStatusStatisticsDto fleetStatusStatisticsDto) {
        List<Integer> types = fleetStatusStatisticsDto.getTypes();
        List<CarStatusStatisticsReport> allList = new ArrayList<>();
        if (types.contains(FleetStateTypeEnum.OFF_LINE.getStatusType())) {
            // 离线统计
            List<CarStatusStatisticsReport> offLineStatisticsLists = getOffLineStatisticsLists(car);
            allList.addAll(offLineStatisticsLists);
        }
        List<CarStatusStatisticsReport> accStatusList = null;
        if (types.contains(FleetStateTypeEnum.ACC_ON.getStatusType()) || types.contains(FleetStateTypeEnum.ACC_OFF.getStatusType())) {
            accStatusList = getAccStatusStatisticsLists(positions, car);
        }
        if (types.contains(FleetStateTypeEnum.ACC_ON.getStatusType())) {
            // acc状态统计
            List<CarStatusStatisticsReport> accOnStateFuture = accStatusList.stream()
                    .filter(item -> item.getType().equals(FleetStateTypeEnum.ACC_ON.getStatusType()))
                    .collect(Collectors.toList());
            // acc状态统计
            allList.addAll(accOnStateFuture);
        }
        if (types.contains(FleetStateTypeEnum.ACC_OFF.getStatusType())) {
            List<CarStatusStatisticsReport> accOffStateFuture = accStatusList.stream()
                    .filter(item -> item.getType().equals(FleetStateTypeEnum.ACC_OFF.getStatusType()))
                    .collect(Collectors.toList());
            // acc状态统计
            allList.addAll(accOffStateFuture);
        }
        if (types.contains(FleetStateTypeEnum.OVERSPEED_STATISTICS.getStatusType())) {
            // 获取超速统计
            List<CarStatusStatisticsReport> overspeedStatisticsLists = getOverspeedStatisticsLists(positions, car);
            allList.addAll(overspeedStatisticsLists);
        }
        if (types.contains(FleetStateTypeEnum.IDLING.getStatusType())) {
            // 获取怠速区间
            List<CarStatusStatisticsReport> idlingStatisticsLists = getIdlingStatisticsLists(positions, car, 180);
            allList.addAll(idlingStatisticsLists);
        }
        if (types.contains(FleetStateTypeEnum.AC_ON.getStatusType())) {
            // ac空调开启统计
            List<CarStatusStatisticsReport> acOnStatisticsLists = getAcOnStatisticsLists(positions, car);
            allList.addAll(acOnStatisticsLists);
        }
        return allList.stream()
                .sorted(Comparator.comparing(CarStatusStatisticsReport::getStartTime))
                .collect(Collectors.toList());
    }

    public void singleCarStateStatistics(Long carId) {
        CarDto car = carService.getByCarId(carId);
        if (car == null) {
            log.error("车辆不存在");
        }
        String nowTime = DateTimeUtil.getNowTime();
        String yesterday = DateTimeUtil.addDays(nowTime, -1);
        yesterday = yesterday.substring(0, 10);
        String startTime = DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, yesterday + " 00:00:00");
        String endTime = DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, yesterday + " 23:59:59");
        // 获取点位数据
        List<Position> positions = positionService.getByImeiAndTime(car.getImei(), startTime, endTime, null);
        if (!CollectionUtils.isEmpty(positions)) {
            LambdaUpdateWrapper<CarStatusStatisticsReport> updateWrapper = Wrappers.lambdaUpdate(CarStatusStatisticsReport.class);
            updateWrapper.eq(CarStatusStatisticsReport::getImei, car.getImei())
                    .le(CarStatusStatisticsReport::getStartTime, endTime)
                    .ge(CarStatusStatisticsReport::getStartTime, startTime);
            carStatusStatisticsReportService.remove(updateWrapper);
            doCarStatusStatistics(positions, car);
        }
    }

    public void fleetStateStatisticsByTime(Long carId, String startTime, String endTime) {
        CarDto car = carService.getByCarId(carId);
        if (car == null) {
            log.error("车辆不存在");
        }

        // 获取点位数据
        List<Position> positions = positionService.getByImeiAndTime(car.getImei(), startTime, endTime, null);
        LambdaUpdateWrapper<CarStatusStatisticsReport> updateWrapper = Wrappers.lambdaUpdate(CarStatusStatisticsReport.class);
        updateWrapper.eq(CarStatusStatisticsReport::getImei, car.getImei())
                .le(CarStatusStatisticsReport::getStartTime, endTime)
                .ge(CarStatusStatisticsReport::getStartTime, startTime);
        carStatusStatisticsReportService.remove(updateWrapper);
        doCarStatusStatistics(positions, car);
    }

    public void fleetStateStatistics() {
        stateStatisticsTask();
    }

    public void stateStatisticsTask() {
        int count = 0;
        for (int i = 1; i > 0; i++) {
            List<Long> entIds = enterpriseService.getEntList(i, BatchLimitConstant.MAX_COUNT_500)
                    .stream().map(RemoteEnterprise::getEntId)
                    .collect(Collectors.toList());

            if (entIds == null || entIds.size() == 0) {
                break;
            }
            count += entIds.size();
            doStateStatisticsTask(entIds);
        }
        log.info("车队-状态统计归档任务！影响用户数量：{}", count);
    }

    public void deleteStatusStaData() {
        DateTime dateTime = DateUtil.offsetDay(DateTimeUtil.getUTCDate(), -31);
        LambdaUpdateWrapper<CarStatusStatisticsReport> updateWrapper = Wrappers.lambdaUpdate(CarStatusStatisticsReport.class);
        updateWrapper.le(CarStatusStatisticsReport::getCreateTime, dateTime);
        carStatusStatisticsReportService.remove(updateWrapper);
    }

    private void doStateStatisticsTask(List<Long> entIds) {
        if (CollUtil.isEmpty(entIds)) {
            return;
        }
        for (Long entId : entIds) {
            Integer entCount = carService.getActiveCountByEntId(entId);
            if (entCount < BatchLimitConstant.MAX_COUNT_1000) {
                List<CarDto> cars = carService.getActiveByEntId(entId, 1, entCount);
                carStatusStatistics(cars);
            } else {
                //分批处理
                int times = entCount / BatchLimitConstant.MAX_COUNT_1000 + 1;
                for (int i = 1; i <= times; i++) {
                    int pageIndex = i;
                    int pageSize = entCount;
                    List<CarDto> cars = carService.getActiveByEntId(entId, pageIndex, pageSize);
                    carStatusStatistics(cars);
                }
            }
        }
    }

    private void carStatusStatistics(List<CarDto> cars) {
        if (CollUtil.isEmpty(cars)) {
            return;
        }
        String nowTime = DateTimeUtil.getNowTime();
        String yesterday = DateTimeUtil.addDays(nowTime, -1);
        yesterday = yesterday.substring(0, 10);
        String startTime = DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, yesterday + " 00:00:00");
        String endTime = DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, yesterday + " 23:59:59");
        for (CarDto car : cars) {
            // 获取点位数据
            List<Position> positions = positionService.getByImeiAndTime(car.getImei(), startTime, endTime, null);
            doCarStatusStatistics(positions, car);
        }
    }

    private void doCarStatusStatistics(List<Position> positions, CarDto car) {
        List<CarStatusStatisticsReport> allList = new ArrayList<>();
        // 离线统计
//        List<TcarStatusStatisticsReport> offlineStatisticsLists = getOffLineStatisticsLists(car);
//        allList.addAll(offlineStatisticsLists);
        // acc状态统计
        List<CarStatusStatisticsReport> accStateStatisticsLists = getAccStatusStatisticsLists(positions, car);
        allList.addAll(accStateStatisticsLists);
        // 获取怠速区间
        List<CarStatusStatisticsReport> idleStatisticsLists = getIdlingStatisticsLists(positions, car, 180);
        allList.addAll(idleStatisticsLists);
        // 获取超速统计
        List<CarStatusStatisticsReport> overspeedStatisticsLists = getOverspeedStatisticsLists(positions, car);
        allList.addAll(overspeedStatisticsLists);
        // ac空调开启统计
        List<CarStatusStatisticsReport> acOnStatisticsLists = getAcOnStatisticsLists(positions, car);
        allList.addAll(acOnStatisticsLists);
        allList = allList.stream().sorted(Comparator.comparing(CarStatusStatisticsReport::getStartTime)).collect(Collectors.toList());
        carStatusStatisticsReportService.saveBatch(allList);
    }

    private List<CarStatusStatisticsReport> getAcOnStatisticsLists(List<Position> positions, CarDto car) {
        if (CollectionUtils.isEmpty(positions)){
            return Collections.emptyList();
        }
        List<List<Position>> acLists = new ArrayList<>();
        List<Position> acList = new ArrayList<>();
        for (int i = 0; i < positions.size(); i++) {
            Position position = positions.get(i);
            //空调:0：关, 1：开
            String acStatus = ExDataUtil.getKeyValue(position.getExData(), "acStatus");
            if (acStatus.equals("1")) {
                acList.add(position);
            } else {
                if (acList.size() > 0) {
                    acLists.add(acList);
                    acList = new ArrayList<>();
                }
            }
            if (acList.size() > 0 && positions.size() - 1 == i) {
                acLists.add(acList);
                acList = new ArrayList<>();
            }
        }
        List<CarStatusStatisticsReport> carStatusStatisticsList = new ArrayList<>();
        for (List<Position> span : acLists) {
            if (span == null || span.size() < 1) {
                continue;
            }
            Position startPoint = span.get(0);
            Position lastPoint = span.get(span.size() - 1);
            Integer ov = getOilConsumption(startPoint, lastPoint, "ov");
            Integer ov2 = getOilConsumption(startPoint, lastPoint, "ov2");
            Date startTime = DateTimeUtil.stringToDateTime(startPoint.getPointDt());
            Date endTime = DateTimeUtil.stringToDateTime(lastPoint.getPointDt());
            long betweenSec = DateUtil.between(startTime, endTime, DateUnit.SECOND);
            String location = getLocation(startPoint, lastPoint);
            int sum = span.stream().mapToInt(Position::getSignalMile).sum();
            Integer allOil = ov + ov2;
            CarStatusStatisticsReport statusStatisticsReport = CarStatusStatisticsReport.builder()
                    .carId(car.getCarId())
                    .imei(car.getImei())
                    .startTime(startTime)
                    .mileage(sum)
                    .endTime(endTime)
                    .duration(String.valueOf(betweenSec))
                    .type(FleetStateTypeEnum.AC_ON.getStatusType())
                    .oil(allOil < 0 ? 0 : allOil)
                    .location(location)
                    .createTime(DateTimeUtil.getUTCNowTimeDate())
                    .build();
            carStatusStatisticsList.add(statusStatisticsReport);
        }
        return carStatusStatisticsList;
    }

    private List<CarStatusStatisticsReport> getOffLineStatisticsLists(CarDto car) {
        List<CarStatusStatisticsReport> carStatusStatisticsList = new ArrayList<>();
        RemoteFleetCarSta item = carService.queryOfflineCarByImei(car.getImei());
        if (Objects.isNull(item)){
            return Collections.emptyList();
        }
        StringJoiner location = new StringJoiner("|");
        if (item.getLat() != null && item.getLon() != null) {
            Coordinate coor = calibrateService.calCoordinate(item.getLat(), item.getLon(), MapConstant.MAP_BAIDU);
            location.add(coor.getLonc() + "," + coor.getLatc())
                    .add(coor.getLonc() + "," + coor.getLatc());
        }
        String startTime = item.getDataDt();
        String endTime = DateTimeUtil.getUTCNowTime();
        long between = DateUtil.between(DateTimeUtil.stringToDateTime(startTime), DateTimeUtil.stringToDateTime(endTime), DateUnit.SECOND);
        CarStatusStatisticsReport statusStatisticsReport = CarStatusStatisticsReport.builder()
                .carId(car.getCarId())
                .imei(car.getImei())
                .mileage(0)
                .oil(0)
                .duration(String.valueOf(between))
                .startTime(DateTimeUtil.stringToDateTime(startTime))
                .endTime(DateTimeUtil.stringToDateTime(endTime))
                .type(FleetStateTypeEnum.OFF_LINE.getStatusType())
                .location(location.toString())
                .createTime(DateTimeUtil.getUTCNowTimeDate())
                .build();
        carStatusStatisticsList.add(statusStatisticsReport);
        return carStatusStatisticsList;
    }

    private List<CarStatusStatisticsReport> getAccStatusStatisticsLists(List<Position> positions, CarDto car) {
        if (CollectionUtils.isEmpty(positions)){
            return Collections.emptyList();
        }
        List<CarStatusStatisticsReport> carStatusStatisticsList = new ArrayList<>();
        List<List<Position>> accStatusLists = new ArrayList<>();
        List<Position> accStatusList = new ArrayList<>();
        String curAccStatus = null;
        for (int i = 0; i < positions.size(); i++) {
            // 获取超速区间
            Position position = positions.get(i);
            String accStatus = ExDataUtil.getKeyValue(position.getExData(), PositionEumDef.Ext_Acc_Status);
            // 如果没有acc状态则跳过
            if (StringUtils.isEmpty(accStatus)) {
                continue;
            }
            // acc关状态
            if (accStatus.equals(PositionEumDef.Ext_Acc_Off.toString())) {
                if (StringUtils.isEmpty(curAccStatus)) {
                    curAccStatus = PositionEumDef.Ext_Acc_Off.toString();
                }
                // 判断是否是acc关闭状态，如果不是则
                if (!PositionEumDef.Ext_Acc_Off.toString().equals(curAccStatus)) {
                    curAccStatus = PositionEumDef.Ext_Acc_Off.toString();
                    if (!CollectionUtils.isEmpty(accStatusList)) {
                        accStatusLists.add(accStatusList);
                        accStatusList = new ArrayList<>();
                    }
                }
                accStatusList.add(position);
            }
            // acc开状态
            if (accStatus.equals(PositionEumDef.Acc_On_Stop.toString())
                    || accStatus.equals(PositionEumDef.Acc_On_Move.toString())) {
                if (StringUtils.isEmpty(curAccStatus)) {
                    curAccStatus = PositionEumDef.Acc_On_Stop.toString();
                }
                if (!PositionEumDef.Acc_On_Stop.toString().equals(curAccStatus)) {
                    curAccStatus = PositionEumDef.Acc_On_Stop.toString();
                    if (!CollectionUtils.isEmpty(accStatusList)) {
                        accStatusLists.add(accStatusList);
                        accStatusList = new ArrayList<>();
                    }
                }
                accStatusList.add(position);
            }
            if (i == positions.size() - 1 && !CollectionUtils.isEmpty(accStatusList)) {
                accStatusLists.add(accStatusList);
            }
        }
        for (List<Position> span : accStatusLists) {
            if (span == null || span.size() < 1) {
                continue;
            }
            Position startPoint = span.get(0);
            Position lastPoint = span.get(span.size() - 1);
            Integer ov = getOilConsumption(startPoint, lastPoint, "ov");
            Integer ov2 = getOilConsumption(startPoint, lastPoint, "ov2");

            Date startTime = DateTimeUtil.stringToDateTime(startPoint.getPointDt());
            Date endTime = DateTimeUtil.stringToDateTime(lastPoint.getPointDt());
            long betweenSec = DateUtil.between(startTime, endTime, DateUnit.SECOND);
            String location = getLocation(startPoint, lastPoint);
            int sum = span.stream().mapToInt(Position::getSignalMile).sum();
            String accStatus = ExDataUtil.getKeyValue(startPoint.getExData(), PositionEumDef.Ext_Acc_Status);
            Integer type = FleetStateTypeEnum.ACC_OFF.getStatusType();
            if (!accStatus.equals(PositionEumDef.Ext_Acc_Off.toString()) && StringUtils.isNotBlank(accStatus)) {
                type = FleetStateTypeEnum.ACC_ON.getStatusType();
            }
            Integer allOil = ov + ov2;
            CarStatusStatisticsReport statusStatisticsReport = CarStatusStatisticsReport.builder()
                    .carId(car.getCarId())
                    .imei(car.getImei())
                    .startTime(startTime)
                    .mileage(sum)
                    .endTime(endTime)
                    .duration(String.valueOf(betweenSec))
                    .type(type)
                    .oil(allOil < 0 ? 0 : allOil)
                    .location(location)
                    .createTime(DateTimeUtil.getUTCNowTimeDate())
                    .build();
            carStatusStatisticsList.add(statusStatisticsReport);
        }
        return carStatusStatisticsList;
    }

    /**
     * 获取超速统计区间
     *
     * @param positions
     * @return
     */
    private List<CarStatusStatisticsReport> getOverspeedStatisticsLists(List<Position> positions, CarDto car) {
        if (CollectionUtils.isEmpty(positions)){
            return Collections.emptyList();
        }
        List<CarStatusStatisticsReport> carStatusStatisticsList = new ArrayList<>();
        List<List<Position>> overspeedLists = new ArrayList<>();
        List<Position> speedList = new ArrayList<>();

        for (int i = 0; i < positions.size(); i++) {
            // 获取超速区间
            Position position = positions.get(i);
            Boolean overSpeed = ACCUtil.getOverSpeed(position.getAlarm());
            if (overSpeed) {
                speedList.add(position);
            } else {
                if (!CollectionUtils.isEmpty(speedList)) {
                    overspeedLists.add(speedList);
                    speedList = new ArrayList<>();
                }
            }
        }
        for (List<Position> span : overspeedLists) {
            if (span == null || span.size() < 1) {
                continue;
            }
            Position startPoint = span.get(0);
            Position lastPoint = span.get(span.size() - 1);
            Boolean endAlarm = ACCUtil.getOverSpeed(lastPoint.getAlarm());
            Integer ov = getOilConsumption(startPoint, lastPoint, "ov");
            Integer ov2 = getOilConsumption(startPoint, lastPoint, "ov2");
            if (endAlarm) {
                Date startTime = DateTimeUtil.stringToDateTime(startPoint.getPointDt());
                Date endTime = DateTimeUtil.stringToDateTime(lastPoint.getPointDt());
                long betweenSec = DateUtil.between(startTime, endTime, DateUnit.SECOND);

                String location = getLocation(startPoint, lastPoint);

                int sum = span.stream().mapToInt(Position::getSignalMile).sum();
                Integer allOil = ov + ov2;
                CarStatusStatisticsReport statusStatisticsReport = CarStatusStatisticsReport.builder()
                        .carId(car.getCarId())
                        .imei(car.getImei())
                        .startTime(startTime)
                        .mileage(sum)
                        .endTime(endTime)
                        .duration(String.valueOf(betweenSec))
                        .type(FleetStateTypeEnum.OVERSPEED_STATISTICS.getStatusType())
                        .oil(allOil < 0 ? 0 : allOil)
                        .location(location)
                        .createTime(DateTimeUtil.getUTCNowTimeDate())
                        .build();
                carStatusStatisticsList.add(statusStatisticsReport);
            }
        }
        return carStatusStatisticsList;
    }


    /**
     * 怠速统计 acc 为 on 且speed < 5  过滤盲区版本
     *
     * @param positions
     * @param car
     * @param stopInterval
     * @return
     */
    public List<CarStatusStatisticsReport> getIdlingStatisticsLists(List<Position> positions, CarDto car, Integer stopInterval) {
        if (CollectionUtils.isEmpty(positions)){
            return Collections.emptyList();
        }
        List<CarStatusStatisticsReport> idleStatisticsLists = new ArrayList<>();
        Boolean haveAcc = DistanceStaUtil.getHaveAcc(positions);
        //无ACC
        if (!haveAcc) {
            return idleStatisticsLists;
        }
        List<List<Position>> spanList = new ArrayList<>();
        List<Position> stopAndAccSpan = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
        //两点时间间隔（默认）超过5小时则终止
        Position prePos = positions.get(0);
        try {
            long preTime = sdf.parse(prePos.getPointDt()).getTime();
            long curTime;
            for (int i = 1; i < positions.size(); i++) {
                Position position = positions.get(i);
                //判断是否acc开
                Boolean accOn = ACCUtil.getSimpleAcc(position.getExData());
                curTime = sdf.parse(position.getPointDt()).getTime();
                if (accOn && position.getSpeed() < 5) {
                    //怠速超过五小时
                    if (curTime - preTime > DING_MAX_SECOND) {
                        preTime = curTime;
                        spanList.add(stopAndAccSpan);
                        stopAndAccSpan = new ArrayList<>();
                        stopAndAccSpan.add(position);
                        continue;
                    }
                    stopAndAccSpan.add(position);
                } else if (stopAndAccSpan.size() > 0) {
                    spanList.add(stopAndAccSpan);
                    stopAndAccSpan = new ArrayList<>();
                }
                preTime = curTime;
            }
        } catch (Exception e) {
            log.error("getIdlingStatisticsLists parse error!!!", e);
        }
        for (List<Position> span : spanList) {
            if (span == null || span.size() <= 1) {
                continue;
            }
            Position startPoint = span.get(0);
            Position lastPoint = span.get(span.size() - 1);
            Date startTime = DateTimeUtil.stringToDateTime(startPoint.getPointDt());
            Date endTime = DateTimeUtil.stringToDateTime(lastPoint.getPointDt());
            long betweenSec = DateUtil.between(startTime, endTime, DateUnit.SECOND);
            if (betweenSec < stopInterval) {
                continue;
            }
            Integer ov = getOilConsumption(startPoint, lastPoint, "ov");
            Integer ov2 = getOilConsumption(startPoint, lastPoint, "ov2");
            String location = getLocation(startPoint, lastPoint);
            Integer allOil = ov + ov2;
            int sum = span.stream().mapToInt(Position::getSignalMile).sum();
            CarStatusStatisticsReport statusStatisticsReport = CarStatusStatisticsReport.builder()
                    .carId(car.getCarId())
                    .imei(car.getImei())
                    .startTime(startTime)
                    .endTime(endTime)
                    .mileage(sum)
                    .duration(String.valueOf(betweenSec))
                    .type(FleetStateTypeEnum.IDLING.getStatusType())
                    .oil(allOil < 0 ? 0 : allOil)
                    .location(location)
                    .createTime(DateTimeUtil.getUTCNowTimeDate())
                    .build();
            idleStatisticsLists.add(statusStatisticsReport);
        }
        return idleStatisticsLists;
    }


    /**
     * 获取开始|结束点位置经纬度
     *
     * @param startPoint
     * @param lastPoint
     * @return
     */
    private String getLocation(Position startPoint, Position lastPoint) {
        calibrateService.calPosition(startPoint, MapConstant.MAP_BAIDU);
        calibrateService.calPosition(lastPoint, MapConstant.MAP_BAIDU);
        StringJoiner location = new StringJoiner("|");
        location.add(startPoint.getLonc() + "," + startPoint.getLatc())
                .add(lastPoint.getLonc() + "," + lastPoint.getLatc());
        return location.toString();
    }

    /**
     * 获取油耗
     *
     * @param startPoint
     * @param lastPoint
     * @param oilKey
     * @return
     */
    private Integer getOilConsumption(Position startPoint, Position lastPoint, String oilKey) {
        String startOv = ExDataUtil.getKeyValue(startPoint.getExData(), oilKey);
        String endOv = ExDataUtil.getKeyValue(lastPoint.getExData(), oilKey);
        Integer ov = 0;
        if (StringUtils.isNotBlank(startOv) && StringUtils.isNotBlank(endOv)) {
            ov = Integer.valueOf(startOv) - Integer.valueOf(endOv);
        }
        return ov;
    }


}
