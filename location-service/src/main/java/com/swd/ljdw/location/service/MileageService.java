package com.swd.ljdw.location.service;

import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.location.entity.dto.mileage.MileageDayStaBaseInfoDto;
import com.swd.ljdw.location.entity.dto.mileage.MileageDayStaFullInfoDto;
import com.swd.ljdw.location.entity.dto.mileage.MileageSportTimeSta;
import com.swd.ljdw.location.entity.dto.mileage.MileageStaBaseInfoDto;
import com.swd.ljdw.location.entity.dto.third.GroupByCarSta;
import com.swd.ljdw.location.entity.po.Position;

import java.util.List;

/**
 * @author lrk
 * @date 2025/9/16
 */
public interface MileageService {

    /**
     * 获取今日里程
     */
    Integer getTodayMileage(Long carId, Integer timeZoneSecond);

    /**
     * 按日获取里程基本信息（里程+停车次数+油量）
     *
     * @param needFuelConsumption 是否需要油量数据
     */
    @Deprecated
    List<MileageDayStaBaseInfoDto> staMileageBaseInfoByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond, Boolean needFuelConsumption);

    /**
     * 按日获取里程基本信息（里程+停车次数+运动时长）
     * <p>
     * 油量专用方法
     */
    @Deprecated
    MileageStaBaseInfoDto staMileageBaseInfoByDayAndSportTime(Long carId, String startTime, String endTime, Integer timeZoneSecond);

    /**
     * 按日获取里程信息（里程+停车次数+超速）
     */
    @Deprecated
    List<MileageDayStaFullInfoDto> staMileageFullInfoByDayExceptOil(Long carId, String startTime, String endTime, Integer timeZoneSecond);

    /**
     * 按日获取里程信息（里程+停车次数+油量+超速）
     */
    @Deprecated
    List<MileageDayStaFullInfoDto> staMileageFullInfoByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond);

    /**
     * 获取单设备实时总里程数
     *
     * @param startTime
     * @param endTime
     * @param car
     * @param timeZoneSecond
     * @return
     */
    Integer getSingleCarRealtimeTotalMileage(String startTime, String endTime, CarDto car, Integer timeZoneSecond);

    /**
     * 获取实时定位点
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param car       设备信息
     * @return
     */
    List<Position> getRealTimePositionData(String startTime, String endTime, CarDto car);

    /**
     * 获取实时定位点
     *
     * @param startTime
     * @param endTime
     * @param car       设备信息
     * @param mapType   地图类型
     * @return
     */
    List<Position> getRealTimePositionData(String startTime, String endTime, CarDto car, Integer mapType);

    /**
     * 获取实时定位点
     *
     * @param startTime
     * @param endTime
     * @param car       设备信息
     * @param mapType   地图类型
     * @param pointType 定位类型
     * @return
     */
    List<Position> getRealTimePositionData(String startTime, String endTime, CarDto car, Integer mapType, Integer pointType);

    /**
     * 获取实时定位点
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
    List<Position> getRealTimePositionData(String startTime, String endTime, CarDto car, Integer mapType, Boolean filter,
                                           Integer pointType, Long stopInterval, Boolean containStopPoint);


    /**
     * 获取单设备实时里程统计数据
     *
     * @param imei
     * @param afterArchiveStart
     * @param afterArchiveEnd
     * @param timeZoneSecond
     * @return
     */
    GroupByCarSta getSingleCarRealtimeMileageSta(String imei, String afterArchiveStart, String afterArchiveEnd, Integer timeZoneSecond);

    /**
     * 获取单设备实时里程统计数据
     *
     * @param imei
     * @param afterArchiveStart
     * @param afterArchiveEnd
     * @param mapType
     * @param timeZoneSecond
     * @return
     */
    GroupByCarSta getSingleCarRealtimeMileageSta(String imei, String afterArchiveStart, String afterArchiveEnd, Integer mapType, Integer timeZoneSecond);

    /**
     * 获取单设备实时里程统计数据
     *
     * @param imei
     * @param afterArchiveStart
     * @param afterArchiveEnd
     * @param mapType
     * @param timeZoneSecond
     * @param needOverSpeedCunt
     * @return
     */
    GroupByCarSta getSingleCarRealtimeMileageSta(String imei, String afterArchiveStart, String afterArchiveEnd, Integer mapType, Integer timeZoneSecond, Boolean needOverSpeedCunt);

    /**
     * 获取多设备实时里程统计数据
     *
     * @param imeis
     * @param afterArchiveStart
     * @param afterArchiveEnd
     * @return
     */
    List<GroupByCarSta> getMultiCarRealtimeMileageSta(List<String> imeis, String afterArchiveStart, String afterArchiveEnd, Boolean needOverSpeedCunt);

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
    List<MileageDayStaFullInfoDto> getSingleCarDataOverviewByDay(String imei, String startTime, String endTime, Integer mapType, Integer timeZoneSecond, Boolean needOverSpeedCunt);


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
    List<MileageDayStaFullInfoDto> getMultiCarDataOverviewByDay(List<String> imeis, String startTime, String endTime, Integer timeZoneSecond, Boolean needOverSpeedCunt);

    /**
     * 获取多设备运行总览数据(归档 + 实时)
     *
     * @param imeis
     * @param startTime
     * @param endTime
     * @return
     */
    List<GroupByCarSta> getMultiCarDataOverview(List<String> imeis, String startTime, String endTime,Integer timeZoneSecond);


    /**
     * 获取单设备总里程与运动时长（归档 + 实时）
     *
     * @param car
     * @param startTime
     * @param endTime
     * @param timeZoneSecond
     * @return
     */
    MileageSportTimeSta getSingleCarMileageDataAndSportTime(CarDto car, String startTime, String endTime, Integer timeZoneSecond);


}
