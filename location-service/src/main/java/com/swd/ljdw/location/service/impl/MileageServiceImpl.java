package com.swd.ljdw.location.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.PointTypeGroupConstant;
import com.swd.ljdw.commons.constant.TdengineColumnType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.entity.dto.mileage.*;
import com.swd.ljdw.location.entity.dto.third.GroupByCarSta;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.service.MileageService;
import com.swd.ljdw.location.service.PositionArchiveService;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 里程服务
 *
 * @author lrk
 * @date 2025/9/18
 */
@Slf4j
@Service
public class MileageServiceImpl implements MileageService {

    private static final Integer SPORT_SPEED_THRESHOLD = 5;

    @Autowired
    private PositionService positionService;

    @Autowired
    private CarService carService;

    @Autowired
    private PositionArchiveService positionArchiveService;

    @Override
    public Integer getTodayMileage(Long carId, Integer timeZoneSecond) {
        String endTime = DateTimeUtil.getUTCNowTime();
        String startTime = DateTimeUtil.getLocalZeroTime(timeZoneSecond);
//        List<MileageDayStaBaseInfoDto> mileageDayStaBaseInfos = staMileageBaseInfoByDay(carId, startTime, endTime, timeZoneSecond, false);
//        if (CollectionUtils.isNotEmpty(mileageDayStaBaseInfos)) {
//            MileageDayStaBaseInfoDto todayMileageDayStaBaseInfoDto = mileageDayStaBaseInfos.stream()
//                    .collect(Collectors.toMap(MileageDayStaBaseInfoDto::getDay, Function.identity()))
//                    // 由于时区问题，可能补充有不是用户时区一天的数据
//                    .get(DateTimeUtil.getLocalNowTime(timeZoneSecond).substring(0, 10));
//            if (Objects.nonNull(todayMileageDayStaBaseInfoDto)) {
//                return todayMileageDayStaBaseInfoDto.getMileage();
//            }
//        }
        CarDto carDto = carService.getByCarId(carId);
        if (Objects.isNull(carDto)) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }
        GroupByCarSta mileageDayStaBaseInfos = getSingleCarRealtimeMileageSta(carDto.getImei(), startTime, endTime, timeZoneSecond);
        if (Objects.nonNull(mileageDayStaBaseInfos)) {
            return mileageDayStaBaseInfos.getMileage();
        }
        return 0;
    }

    @Override
    @Deprecated
    public List<MileageDayStaBaseInfoDto> staMileageBaseInfoByDay(Long carId, String startTime, String endTime,
                                                                  Integer timeZoneSecond, Boolean needFuelConsumption) {
        CarDto carDto = carService.getByCarId(carId);
        if (Objects.isNull(carDto)) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }

        return innerStaMileageBaseInfoByDay(null, startTime, endTime, timeZoneSecond, carDto, needFuelConsumption);
    }

    @Override
    @Deprecated
    public MileageStaBaseInfoDto staMileageBaseInfoByDayAndSportTime(Long carId, String startTime, String endTime,
                                                                     Integer timeZoneSecond) {
        CarDto carDto = carService.getByCarId(carId);
        if (Objects.isNull(carDto)) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }

        return getMileageDayStaBaseInfosAndSportTime(startTime, endTime, timeZoneSecond, carDto);
    }

    @Override
    @Deprecated
    public List<MileageDayStaFullInfoDto> staMileageFullInfoByDayExceptOil(Long carId, String startTime, String endTime,
                                                                           Integer timeZoneSecond) {
        return staMileageFullInfoByDayWithFuelConsumptionFlag(carId, startTime, endTime, timeZoneSecond, false);
    }

    @Override
    @Deprecated
    public List<MileageDayStaFullInfoDto> staMileageFullInfoByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond) {
        return staMileageFullInfoByDayWithFuelConsumptionFlag(carId, startTime, endTime, timeZoneSecond, true);
    }

    @Deprecated
    private List<MileageDayStaFullInfoDto> staMileageFullInfoByDayWithFuelConsumptionFlag(Long carId, String startTime,
                                                                                          String endTime, Integer timeZoneSecond,
                                                                                          Boolean needFuelConsumption) {
        CarDto carDto = carService.getByCarId(carId);
        if (Objects.isNull(carDto)) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }

        List<MileageDayStaBaseInfoDto> mileageDayStaBaseInfos = staMileageBaseInfoByDay(carId, startTime, endTime, timeZoneSecond, needFuelConsumption);
        List<MileageDayStaFullInfoDto> mileageDayStaFullInfos = staSpeedCount(carDto, startTime, endTime, timeZoneSecond);
        return mergeBaseInfo(mileageDayStaBaseInfos, mileageDayStaFullInfos);
    }

    /**
     * 将基础信息和其他信息进行合并
     */
    @Deprecated
    private List<MileageDayStaFullInfoDto> mergeBaseInfo(List<MileageDayStaBaseInfoDto> mileageDayStaBaseInfos, List<MileageDayStaFullInfoDto> mileageDayStaFullInfos) {
        List<MileageDayStaFullInfoDto> target = BeanUtil.copyToList(mileageDayStaBaseInfos, MileageDayStaFullInfoDto.class);
        Map<String, MileageDayStaFullInfoDto> dayMap = mileageDayStaFullInfos.stream().collect(Collectors.toMap(MileageDayStaFullInfoDto::getDay, Function.identity()));
        target.forEach(v -> {
            MileageDayStaFullInfoDto item = dayMap.get(v.getDay());
            if (Objects.nonNull(item)) {
                v.setOverSpeedCount(item.getOverSpeedCount());
            } else {
                v.setOverSpeedCount(0);
            }
        });
        return target;
    }

    /**
     * 统计超速信息
     */
    private List<MileageDayStaFullInfoDto> staSpeedCount(CarDto carDto, String startTime, String endTime, Integer timeZoneSecond) {
        List<MileageDaySta> mileageDayStas = positionService.overSpeedCountStaByDay(carDto.getImei(), startTime, endTime, timeZoneSecond);
        return BeanUtil.copyToList(mileageDayStas, MileageDayStaFullInfoDto.class);
    }

    /**
     * 补充没数据的日期
     */
    private List<MileageDayStaBaseInfoDto> fillEmptyDate(List<MileageDayStaBaseInfoDto> dayStaBaseInfos, List<String> dates) {
        Map<String, MileageDayStaBaseInfoDto> day2StaBaseInfo = dayStaBaseInfos.stream().collect(Collectors.toMap(MileageDayStaBaseInfoDto::getDay, Function.identity()));
        dates.forEach(v -> {
            if (!day2StaBaseInfo.containsKey(v)) {
                day2StaBaseInfo.put(v, MileageDayStaBaseInfoDto.buildEmpty(v));
            }
        });
        return day2StaBaseInfo.values().stream()
                .sorted(Comparator.comparing(MileageDayStaBaseInfoDto::getDay))
                .collect(Collectors.toList());
    }

    /**
     * 统计基本数据，当外部传递的positions有数据时就使用该数据
     */
    private List<MileageDayStaBaseInfoDto> innerStaMileageBaseInfoByDay(List<Position> positions, String startTime,
                                                                        String endTime, Integer timeZoneSecond,
                                                                        CarDto car, Boolean needFuelConsumption) {
        if (CollectionUtils.isEmpty(positions)) {
            positions = getPositions(startTime, endTime, car, false);
        }
        if (CollectionUtils.isEmpty(positions)) {
            return buildEmptyBaseInfoDtos(startTime, endTime, timeZoneSecond);
        }

        Map<String, MileageDayStaBaseInfoDto> mileageDayStaBaseInfoMap = positions.stream()
                .collect(Collectors.toMap(
                        v -> getCurDay(v.getOriginalPointDt(), timeZoneSecond),
                        this::buildMileageDayStaBaseInfo,
                        this::sum
                ));

        // 填充day
        mileageDayStaBaseInfoMap.forEach((k, v) -> {
            v.setDay(k);
        });
        List<MileageDayStaBaseInfoDto> dayStaBaseInfos = new ArrayList<>(mileageDayStaBaseInfoMap.values());
        List<MileageDayStaBaseInfoDto> result = fillEmptyDate(dayStaBaseInfos,
                DateTimeUtil.getBetweenDates(DateTimeUtil.converUtC0ToLoaclTime(startTime, timeZoneSecond), DateTimeUtil.converUtC0ToLoaclTime(endTime, timeZoneSecond)));

        // 填充油量
        if (needFuelConsumption) {
            fillFuelConsumption(result, positions, timeZoneSecond, car);
        }

        return result;
    }

    private List<MileageDayStaBaseInfoDto> buildEmptyBaseInfoDtos(String startTime, String endTime, Integer timeZoneSecond) {
        return fillEmptyDate(Collections.emptyList(),
                DateTimeUtil.getBetweenDates(DateTimeUtil.converUtC0ToLoaclTime(startTime, timeZoneSecond), DateTimeUtil.converUtC0ToLoaclTime(endTime, timeZoneSecond)));
    }

    /**
     * 获取单设备实时总里程数
     *
     * @param startTime
     * @param endTime
     * @param car
     * @param timeZoneSecond
     * @return
     */
    @Override
    public Integer getSingleCarRealtimeTotalMileage(String startTime, String endTime, CarDto car, Integer timeZoneSecond) {
        GroupByCarSta mileageDayStaBaseInfos = getSingleCarRealtimeMileageSta(car.getImei(), startTime, endTime, timeZoneSecond);
        if (Objects.nonNull(mileageDayStaBaseInfos)) {
            return mileageDayStaBaseInfos.getMileage();
        }
        return 0;
    }

    /**
     * 获取单设备实时里程定位数据
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param car       设备信息
     * @return
     */
    @Override
    public List<Position> getRealTimePositionData(String startTime, String endTime, CarDto car) {
        return getRealTimePositionData(startTime, endTime, car, null);
    }

    /**
     * 查询单设备实时里程定位数据
     *
     * @param startTime
     * @param endTime
     * @param car       设备信息
     * @param mapType   地图类型
     * @return
     */
    @Override
    public List<Position> getRealTimePositionData(String startTime, String endTime, CarDto car, Integer mapType) {
        return getRealTimePositionData(startTime, endTime, car, mapType, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
    }

    /**
     * 获取单设备实时里程定位数据
     *
     * @param startTime
     * @param endTime
     * @param car
     * @param mapType
     * @param pointType
     * @return
     */
    @Override
    public List<Position> getRealTimePositionData(String startTime, String endTime, CarDto car, Integer mapType, Integer pointType) {
        return getRealTimePositionData(startTime, endTime, car, mapType, Boolean.TRUE, pointType, 180L, false);
    }

    /**
     * 获取单设备实时里程定位数据
     *
     * @param startTime
     * @param endTime
     * @param car              设备信息
     * @param mapType          地图类型
     * @param filter           是否过滤
     * @param pointType        定位类型
     * @param stopInterval     停留时间间隔
     * @param containStopPoint 是否包含停留点
     * @return
     */
    @Override
    public List<Position> getRealTimePositionData(String startTime, String endTime, CarDto car, Integer mapType, Boolean filter,
                                                  Integer pointType, Long stopInterval, Boolean containStopPoint) {
        if (Objects.isNull(filter)) {
            filter = true;
        }
        if (Objects.isNull(stopInterval)) {
            stopInterval = 180L;
        }
        if (Objects.isNull(containStopPoint)) {
            containStopPoint = false;
        }
        List<Position> positions = positionService.getByImeiAndTime(car.getImei(), startTime, endTime, mapType);
        positions = HistoryFilterUtil.filterPositionByPointType(positions, pointType);
        positions = HistoryFilterUtil.filterPosition(filter, car.getMachineType(), positions, stopInterval, containStopPoint);
        return positions;
    }


    /***
     * 获取单设备实时里程统计数据
     * @param imei
     * @param afterArchiveStart
     * @param afterArchiveEnd
     * @param timeZoneSecond
     * @return
     */
    @Override
    public GroupByCarSta getSingleCarRealtimeMileageSta(String imei, String afterArchiveStart, String afterArchiveEnd, Integer timeZoneSecond) {
        return getSingleCarRealtimeMileageSta(imei, afterArchiveStart, afterArchiveEnd, null, timeZoneSecond, false);
    }

    /***
     * 获取单设备实时里程统计数据
     * @param imei
     * @param afterArchiveStart
     * @param afterArchiveEnd
     * @param mapType
     * @param timeZoneSecond
     * @return
     */
    @Override
    public GroupByCarSta getSingleCarRealtimeMileageSta(String imei, String afterArchiveStart, String afterArchiveEnd, Integer mapType, Integer timeZoneSecond) {
        return getSingleCarRealtimeMileageSta(imei, afterArchiveStart, afterArchiveEnd, mapType, timeZoneSecond, true);
    }

    /***
     * 获取单设备实时里程统计数据
     * @param imei
     * @param afterArchiveStart
     * @param afterArchiveEnd
     * @param mapType
     * @param timeZoneSecond
     * @return
     */
    @Override
    public GroupByCarSta getSingleCarRealtimeMileageSta(String imei, String afterArchiveStart, String afterArchiveEnd, Integer mapType, Integer timeZoneSecond, Boolean needOverSpeedCunt) {
        List<Position> positionsDB = positionService.getByImeiAndTime(imei, afterArchiveStart, afterArchiveEnd, mapType);
        GroupByCarSta groupByCarStas = DistanceStaUtil.singleCarMileageSta(imei, positionsDB, false);
        if (needOverSpeedCunt) {
            // 设置超速报警统计数据
            Map<String, Integer> imeiOverSpeedCountMap = getSingleCarOverspeedAlarmCount(imei, afterArchiveStart, afterArchiveEnd, timeZoneSecond);
            Integer count = imeiOverSpeedCountMap.get(groupByCarStas.getImei());
            if (Objects.nonNull(count)) {
                groupByCarStas.setOverSpeedCount(count);
            } else {
                groupByCarStas.setOverSpeedCount(0);
            }
        }
        return groupByCarStas;
    }


    /**
     * 获取多设备实时里程统计数据
     *
     * @param imeis
     * @param afterArchiveStart
     * @param afterArchiveEnd
     * @return
     */
    @Override
    public List<GroupByCarSta> getMultiCarRealtimeMileageSta(List<String> imeis, String afterArchiveStart, String afterArchiveEnd, Boolean needOverSpeedCunt) {
        List<Position> positionsDB = positionService.getByImeisAndTime(imeis, afterArchiveStart, afterArchiveEnd);

        List<GroupByCarSta> groupByCarStas = DistanceStaUtil.mileageImeiSta(positionsDB);
        if (needOverSpeedCunt) {
            Map<String, Integer> imeiOverSpeedCountMap = getMultiCarOverSpeedAlarmCount(imeis, afterArchiveStart, afterArchiveEnd);
            groupByCarStas.stream().forEach(carSta -> {
                final String imei = carSta.getImei();
                Integer count = imeiOverSpeedCountMap.get(imei);
                if (Objects.nonNull(count)) {
                    carSta.setOverSpeedCount(count);
                }
            });
        }
        return groupByCarStas;
    }

    /**
     * 获取多设备超速报警统计数据
     *
     * @param imeis
     * @param afterArchiveStart
     * @param afterArchiveEnd
     * @return
     */
    @NotNull
    private Map<String, Integer> getMultiCarOverSpeedAlarmCount(List<String> imeis, String afterArchiveStart, String afterArchiveEnd) {
        List<GroupByCarSta> overSpeedGroupByImei = positionService.getOverSpeedGroupByImei(imeis, afterArchiveStart, afterArchiveEnd);
        Map<String, Integer> imeiOverSpeedCountMap = overSpeedGroupByImei.stream()
                .collect(Collectors.toMap(GroupByCarSta::getImei, GroupByCarSta::getOverSpeedCount));
        return imeiOverSpeedCountMap;
    }

    /**
     * 获取单设备运行总览数据(归档 + 实时)
     *
     * @param imei
     * @param startTime
     * @param endTime
     * @param mapType
     * @param timeZoneSecond
     * @param needOverSpeedCunt
     * @return
     */
    public List<MileageDayStaFullInfoDto> getSingleCarDataOverviewByDay(String imei, String startTime, String endTime, Integer mapType, Integer timeZoneSecond, Boolean needOverSpeedCunt) {
        return getMultiCarDataOverviewByDay(Arrays.asList(imei), startTime, endTime, timeZoneSecond, needOverSpeedCunt);
    }

    /**
     * 获取多设备运行总览数据(归档 + 实时)
     *
     * @param imeis
     * @param startTime
     * @param endTime
     * @param timeZoneSecond
     * @param needOverSpeedCunt
     * @return
     */
    @Override
    public List<MileageDayStaFullInfoDto> getMultiCarDataOverviewByDay(List<String> imeis, String startTime, String endTime, Integer timeZoneSecond, Boolean needOverSpeedCunt) {
        if (Objects.isNull(needOverSpeedCunt)) {
            needOverSpeedCunt = false;
        }
        // 转成客户本地时区
        String startTimeCur = DateTimeUtil.converUtC0ToLoaclTime(startTime, timeZoneSecond);
        String endTimeCur = DateTimeUtil.converUtC0ToLoaclTime(endTime, timeZoneSecond);
        // 初始化数据
        List<String> dates = DateTimeUtil.getBetweenDates(startTimeCur, endTimeCur);
        Map<String, MileageDayStaFullInfoDto> resMap = new HashMap<>();
        dates.forEach(date -> {
            resMap.put(date, new MileageDayStaFullInfoDto(date, 0, 0, -1D, 0));
        });

        // 数据时间区间
//        ArchiveTimeDto timeDto = com.swd.ljdw.location.util.DateTimeUtil.getSegmentArchiveTime(startTime, endTime);
        ArchiveTimeDto timeDto = ArchiveTimeUtils.getSegmentArchiveTime(startTime, endTime, timeZoneSecond);

        // 计算归档前的实时数据
        if (StringUtil.isNotBlank(timeDto.getBeforArchiveStart()) && StringUtil.isNotBlank(timeDto.getBeforArchiveEnd())) {
            String beforArchiveStart = timeDto.getBeforArchiveStart();
            String beforArchiveEnd = timeDto.getBeforArchiveEnd();

            List<GroupByCarSta> mileageAndStopCountSta = getMultiCarRealtimeMileageSta(imeis, beforArchiveStart, beforArchiveEnd, needOverSpeedCunt);
            String curDay = getCurDay(beforArchiveEnd, timeZoneSecond);
            mileageAndStopCountSta.forEach(item -> {
                // 按天进行归档数据统计
                MileageDayStaFullInfoDto newDto = new MileageDayStaFullInfoDto();
                newDto.setMileage(item.getMileage());
                newDto.setOverSpeedCount(item.getOverSpeedCount());
                newDto.setDay(curDay);
                newDto.setStopCount(item.getStopCount());
                if (resMap.containsKey(curDay)) {
                    MileageDayStaFullInfoDto existingDto = resMap.get(curDay);
                    existingDto.setMileage(existingDto.getMileage() + newDto.getMileage());
                    existingDto.setStopCount(existingDto.getStopCount() + newDto.getStopCount());
                    existingDto.setOverSpeedCount(existingDto.getOverSpeedCount() + newDto.getOverSpeedCount());
                    resMap.put(curDay, existingDto);
                } else {
                    resMap.put(curDay, newDto);
                }
            });
        }
        // 归档数据统计
        if (StringUtil.isNotBlank(timeDto.getArchiveStartTime()) && StringUtil.isNotBlank(timeDto.getArchiveEndTime())){
            String archiveEndTime = timeDto.getArchiveEndTime();
            String archivedBoundaryTime = DateTimeUtil.getYesterday1600Str();

            if (archivedBoundaryTime.compareTo(archiveEndTime) < 0) {
                List<GroupByCarSta> multiCarRealtimeMileageSta = getMultiCarRealtimeMileageSta(imeis, archivedBoundaryTime, archiveEndTime, needOverSpeedCunt);
                multiCarRealtimeMileageSta.forEach(carSta -> {
                    // utc时间转用户当地时间
                    String curDay = getCurDay(archiveEndTime, timeZoneSecond);

                    if (resMap.containsKey(curDay)) {
                        MileageDayStaFullInfoDto existingDto = resMap.get(curDay);
                        existingDto.setMileage(existingDto.getMileage() + carSta.getMileage());
                        existingDto.setStopCount(existingDto.getStopCount() + carSta.getStopCount());
                        existingDto.setOverSpeedCount(existingDto.getOverSpeedCount() + carSta.getOverSpeedCount());
                        resMap.put(curDay, existingDto);
                    } else {
                        MileageDayStaFullInfoDto newDto = new MileageDayStaFullInfoDto();
                        newDto.setMileage(newDto.getMileage());
                        newDto.setStopCount(newDto.getStopCount());
                        newDto.setOverSpeedCount(newDto.getOverSpeedCount());
                        resMap.put(curDay, newDto);
                    }
                });
            }

            List<MileageDayStaFullInfoDto> dayStaBaseInfos = getMultiMileageDayArchiveSta(imeis, timeZoneSecond, timeDto);

            // 累加归档数据
            dayStaBaseInfos.forEach(item -> {
                MileageDayStaFullInfoDto mileageDayStaFullInfoDto = resMap.get(item.getDay());
                if (Objects.isNull(mileageDayStaFullInfoDto)){
                    log.warn("无需此日期的归档数据：{}",item.getDay());
                    return;
                }
                mileageDayStaFullInfoDto.setMileage(mileageDayStaFullInfoDto.getMileage() + item.getMileage());
                mileageDayStaFullInfoDto.setStopCount(mileageDayStaFullInfoDto.getStopCount() + item.getStopCount());
                mileageDayStaFullInfoDto.setOverSpeedCount(mileageDayStaFullInfoDto.getOverSpeedCount()+item.getOverSpeedCount());
                resMap.put(item.getDay(), mileageDayStaFullInfoDto);
            });
        }

        // 计算归档后的实时数据
        if (CharSequenceUtil.isNotBlank(timeDto.getAfterArchiveStart())) {
            String afterArchiveStart = timeDto.getAfterArchiveStart();
            String afterArchiveEnd = timeDto.getAfterArchiveEnd();
            // 获取当前utc时间
            String curTime = DateTimeUtil.getUTCNowTime();
            if (afterArchiveEnd.compareTo(curTime) > 0) {
                afterArchiveEnd = curTime;
            }

            List<GroupByCarSta> mileageAndStopCountSta = getMultiCarRealtimeMileageSta(imeis, afterArchiveStart, afterArchiveEnd, needOverSpeedCunt);
            // utc时间转用户当地时间
            String curDay = getCurDay(afterArchiveEnd, timeZoneSecond);

            mileageAndStopCountSta.forEach(item -> {
                // 按天进行归档数据统计
                MileageDayStaFullInfoDto newDto = new MileageDayStaFullInfoDto();
                newDto.setMileage(item.getMileage());
                newDto.setOverSpeedCount(item.getOverSpeedCount());
                newDto.setDay(curDay);
                newDto.setStopCount(item.getStopCount());
                if (resMap.containsKey(curDay)) {
                    MileageDayStaFullInfoDto existingDto = resMap.get(curDay);
                    existingDto.setMileage(existingDto.getMileage() + newDto.getMileage());
                    existingDto.setStopCount(existingDto.getStopCount() + newDto.getStopCount());
                    existingDto.setOverSpeedCount(existingDto.getOverSpeedCount() + newDto.getOverSpeedCount());
                    resMap.put(curDay, existingDto);
                } else {
                    resMap.put(curDay, newDto);
                }
            });
        }

        // 排序
        return resMap.values().stream()
                .sorted(Comparator.comparing(MileageDayStaFullInfoDto::getDay))
                .collect(Collectors.toList());
    }

    /**
     * 获取单设备每日里程统计(归档数据)
     *
     * @param imei
     * @return
     */
    @NotNull
    private List<MileageDayStaFullInfoDto> getSingleMileageDayArchiveSta(String imei, Integer timeZoneSecond, ArchiveTimeDto timeDto) {
        return getMultiMileageDayArchiveSta(Arrays.asList(imei), timeZoneSecond, timeDto);
    }


    /**
     * 获取多设备每日里程统计(归档数据 + 实时)
     *
     * @param imeis
     * @return
     */
    @NotNull
    private List<MileageDayStaFullInfoDto> getMultiMileageDayArchiveSta(List<String> imeis, Integer timeZoneSecond, ArchiveTimeDto timeDto) {
        // 查询归档数据
        List<PositionArchive> positionArchives = getPositionArchives(imeis, timeDto, timeZoneSecond);

        Map<String, MileageDayStaFullInfoDto> map = new HashMap<>();
        for (PositionArchive archive : positionArchives) {
            // 归档createTime 为 utc+8时区,将归档时间转成utc时间
            String day = DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, archive.getCreateTime());
            // utc时间转用户当地时间
            String curDay = getCurDay(day, timeZoneSecond);

            // 按天进行归档数据统计
            MileageDayStaFullInfoDto newDto = new MileageDayStaFullInfoDto();
            newDto.setMileage(archive.getMileages());
            newDto.setDay(curDay);
            newDto.setStopCount(archive.getStops());
            newDto.setOverSpeedCount(archive.getSpeeds());
            if (map.containsKey(curDay)) {
                MileageDayStaFullInfoDto existingDto = map.get(curDay);
                existingDto.setMileage(existingDto.getMileage() + newDto.getMileage());
                existingDto.setStopCount(existingDto.getStopCount() + newDto.getStopCount());
                existingDto.setOverSpeedCount(existingDto.getOverSpeedCount() + newDto.getOverSpeedCount());
                map.put(curDay, existingDto);
            } else {
                map.put(curDay, newDto);
            }
        }
        List<MileageDayStaFullInfoDto> dayStaBaseInfos = new ArrayList<>(map.values());
        return dayStaBaseInfos;
    }


    /**
     * 获取多设备数据总览数据(归档 + 实时数据)
     *
     * @param imeis
     * @param startTime
     * @param endTime
     * @return
     */
    @Override
    public List<GroupByCarSta> getMultiCarDataOverview(List<String> imeis, String startTime, String endTime,Integer timeZoneSecond) {
        // 转成客户本地时区
        String startTimeCur = DateTimeUtil.converUtC0ToLoaclTime(startTime, timeZoneSecond);
        String endTimeCur = DateTimeUtil.converUtC0ToLoaclTime(endTime, timeZoneSecond);

        // 初始化数据
        List<String> dates = DateTimeUtil.getBetweenDates(startTimeCur, endTimeCur);
        Map<String, MileageDayStaFullInfoDto> resMap = new HashMap<>();
        dates.forEach(date -> {
            resMap.put(date, new MileageDayStaFullInfoDto(date, 0, 0, -1D, 0));
        });

        // 数据时间区间
//        ArchiveTimeDto timeDto = com.swd.ljdw.location.util.DateTimeUtil.getSegmentArchiveTime(startTime, endTime);
        ArchiveTimeDto timeDto = ArchiveTimeUtils.getSegmentArchiveTime(startTime, endTime, timeZoneSecond);
        // 查询归档数据
        List<PositionArchive> positionArchives = getPositionArchives(imeis, timeDto, timeZoneSecond);

        // 每日统计
        Map<String, GroupByCarSta> map = new HashMap<>();
        for (PositionArchive archive : positionArchives) {
            // 归档createTime 为 utc+8时区,将归档时间转成utc时间
            String day = DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, archive.getCreateTime());
            // utc时间转用户当地时间
            String curDay = getCurDay(day, timeZoneSecond);
            if (!resMap.containsKey(curDay)){
                continue;
            }
            String imei = archive.getImei();
            GroupByCarSta newDto = new GroupByCarSta();
            newDto.setImei(imei);
            newDto.setOverSpeedCount(archive.getSpeeds());
            newDto.setMileage(archive.getMileages());
            newDto.setStopCount(archive.getStops());
            if (map.containsKey(imei)) {
                GroupByCarSta existingDto = map.get(imei);
                existingDto.setMileage(existingDto.getMileage() + newDto.getMileage());
                existingDto.setStopCount(existingDto.getStopCount() + newDto.getStopCount());
                existingDto.setOverSpeedCount(existingDto.getOverSpeedCount() + newDto.getOverSpeedCount());
                map.put(imei, existingDto);
            } else {
                map.put(imei, newDto);
            }
        }

        // 查询实时数据
        if (CharSequenceUtil.isNotBlank(timeDto.getAfterArchiveStart())) {
            String afterArchiveStart = timeDto.getAfterArchiveStart();
            String afterArchiveEnd = timeDto.getAfterArchiveEnd();
            List<GroupByCarSta> mileageAndStopCountSta = getMultiCarRealtimeMileageSta(imeis, afterArchiveStart, afterArchiveEnd, true);
            mileageAndStopCountSta.forEach(newDto -> {
                String imei = newDto.getImei();
                if (map.containsKey(newDto.getImei())) {
                    GroupByCarSta existingDto = map.get(imei);
                    existingDto.setMileage(existingDto.getMileage() + newDto.getMileage());
                    existingDto.setStopCount(existingDto.getStopCount() + newDto.getStopCount());
                    existingDto.setOverSpeedCount(existingDto.getOverSpeedCount() + newDto.getOverSpeedCount());
                    map.put(imei, existingDto);
                } else {
                    map.put(imei, newDto);
                }
            });
        }
        List<GroupByCarSta> result = new ArrayList<>(map.values());
        return result;
    }


    /**
     * 获取单设备总里程与运动时长（归档 + 实时）
     *
     * @param car
     * @param startTime
     * @param endTime
     * @param timeZoneSecond
     * @return
     */
    @Override
    public MileageSportTimeSta getSingleCarMileageDataAndSportTime(CarDto car, String startTime, String endTime, Integer timeZoneSecond) {
        String imei = car.getImei();
        List<MileageDayStaFullInfoDto> singleCarDataOverview = getSingleCarDataOverviewByDay(imei, startTime, endTime, null, timeZoneSecond, false);
        Integer totalMileage = singleCarDataOverview.stream()
                .mapToInt(MileageDayStaFullInfoDto::getMileage)
                .sum();

        MileageSportTimeSta res = new MileageSportTimeSta();
        res.setMileage(totalMileage);
        List<Position> realTimePositionData = getRealTimePositionData(startTime, endTime, car, null);
        res.setSportTime(calculateSportTime(realTimePositionData));
        return res;
    }

    /**
     * 获取多设备里程归档数据
     *
     * @param imeis
     * @param timeDto
     * @return
     */
    private List<PositionArchive> getPositionArchives(List<String> imeis, ArchiveTimeDto timeDto,Integer timeZoneSecond) {
        if (Objects.isNull(timeZoneSecond)){
            timeZoneSecond = -8 * 3600;
        }
        // 查询归档数据
        String archiveStartTime = DateTimeUtil.getUTCTimeByTimeZone(-8 * 3600, timeDto.getArchiveStartTime());
        String archiveEndTime = DateTimeUtil.getUTCTimeByTimeZone(-8 * 3600, timeDto.getArchiveEndTime());
//        String archiveStartTime = DateTimeUtil.getUTCTimeByTimeZone(-1 * timeZoneSecond, timeDto.getArchiveStartTime());
//        String archiveEndTime = DateTimeUtil.getUTCTimeByTimeZone(-1 * timeZoneSecond, timeDto.getArchiveEndTime());
        List<PositionArchive> positionArchives = positionArchiveService.getByImeis(archiveStartTime, archiveEndTime, imeis);
        return positionArchives;
    }


    /**
     * 单设备实时超速报警统计
     */
    @NotNull
    private Map<String, Integer> getSingleCarOverspeedAlarmCount(String imei, String afterArchiveStart, String afterArchiveEnd, Integer timeZoneSecond) {
        // 单设备实时超速报警统计
        List<MileageDaySta> overSpeedGroupByImei = positionService.overSpeedCountStaByDay(imei, afterArchiveStart, afterArchiveEnd, timeZoneSecond);
        Map<String, Integer> imeiOverSpeedCountMap = overSpeedGroupByImei.stream().collect(Collectors.toMap(MileageDaySta::getImei, MileageDaySta::getOverSpeedCount));
        return imeiOverSpeedCountMap;
    }


    private List<Position> getPositions(String startTime, String endTime, CarDto car, Boolean containStopPoint) {
        List<Position> positions = positionService.getByImeiAndTimePagedForMil(car.getImei(), startTime, endTime, null, TdengineColumnType.MILLAGE.getType());
//        List<Position> positions = positionService.getByImeiAndTime(car.getImei(), startTime, endTime, null);
        positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
        positions = HistoryFilterUtil.filterPosition(Boolean.TRUE, car.getMachineType(), positions, 180L, containStopPoint);
        return positions;
    }

    private MileageStaBaseInfoDto getMileageDayStaBaseInfosAndSportTime(String startTime, String endTime, Integer timeZoneSecond, CarDto car) {
        // 查两次点位，一次包含静止点，一次不包含静止点
        // 包含静止点的数据用来返回运动时长
        // 不包含静止点位的数据用来返回里程
        List<Position> containPositions = getPositions(startTime, endTime, car, true);
        List<Position> notContainPositions = getPositions(startTime, endTime, car, false);
        if (CollectionUtils.isEmpty(notContainPositions)) {
            return MileageStaBaseInfoDto.EMPTY;
        }

        MileageStaBaseInfoDto noContainDto = MileageStaBaseInfoDto.builder()
                .dayStaBaseInfos(innerStaMileageBaseInfoByDay(notContainPositions, startTime, endTime, timeZoneSecond, car, false))
                .sportTime(calculateSportTime(notContainPositions))
                .build();

        MileageStaBaseInfoDto containDto = MileageStaBaseInfoDto.builder()
                .dayStaBaseInfos(innerStaMileageBaseInfoByDay(containPositions, startTime, endTime, timeZoneSecond, car, false))
                .sportTime(calculateSportTime(containPositions))
                .build();

        noContainDto.setSportTime(containDto.getSportTime());
        return noContainDto;
    }

    private void fillFuelConsumption(List<MileageDayStaBaseInfoDto> mileageDayStaBaseInfos, List<Position> positions, Integer timeZoneSecond, CarDto car) {
        if (MachineTypeID.oilStatisticMachineType.contains(car.getMachineType())) {
            // 这里不调用油量归档接口，减少耦合
            return;
        }

        // 沿用之前的油量统计
        Double fuelConsumption = car.getFuelConsumption();
        MileageDto mileageDto = new MileageDto(car.getImei(), fuelConsumption, null, null, timeZoneSecond);
        DistanceStaUtil.fillFuelConsumption(positions, mileageDto, mileageDayStaBaseInfos);
    }

    /**
     * 计算运动时长
     */
    private Long calculateSportTime(List<Position> positions) {
        long sportTime = 0;
        for (int i = 1; i < positions.size(); i++) {
            Position curPosition = positions.get(i);
            if (curPosition.getSpeed() > SPORT_SPEED_THRESHOLD) {
                Position prePosition = positions.get(i - 1);
                Long curTime = DateTimeUtil.StringToNumber(curPosition.getOriginalPointDt());
                Long preTime = DateTimeUtil.StringToNumber(prePosition.getOriginalPointDt());
                sportTime += curTime - preTime;
            }
        }
        return sportTime;
    }

    private MileageDayStaBaseInfoDto buildMileageDayStaBaseInfo(Position position) {
        MileageDayStaBaseInfoDto mileageDayStaBaseInfoDto = new MileageDayStaBaseInfoDto();
        mileageDayStaBaseInfoDto.setMileage(position.getSignalMile());
        mileageDayStaBaseInfoDto.setStopCount(BooleanUtils.isTrue(position.getIsStop()) ? 1 : 0);
        mileageDayStaBaseInfoDto.setFuelConsumptionSum(-1D);
        return mileageDayStaBaseInfoDto;
    }

    private MileageDayStaBaseInfoDto sum(MileageDayStaBaseInfoDto existValue, MileageDayStaBaseInfoDto newValue) {
        // 同一天的累加
        existValue.setMileage(existValue.getMileage() + newValue.getMileage());
        existValue.setStopCount(existValue.getStopCount() + newValue.getStopCount());
        return existValue;
    }

    private String getCurDay(String pointDt, Integer timeZoneSecond) {
        return DateTimeUtil.converUtC0ToLoaclTime(pointDt, timeZoneSecond).substring(0, 10);
    }

}
