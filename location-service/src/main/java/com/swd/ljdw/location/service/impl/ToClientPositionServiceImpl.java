package com.swd.ljdw.location.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.api.pojo.location.business.OverSpeedStaResDto;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.DataStatisticDto;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaReqDto;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResDto;
import com.swd.ljdw.api.pojo.location.mileage.MileageData;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverview;
import com.swd.ljdw.api.pojo.location.mileage.TodayMileageVo;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.location.entity.dto.appToClient.ToClientUser;
import com.swd.ljdw.location.entity.dto.appToClient.req.ToClientDistanceStaDto;
import com.swd.ljdw.location.entity.dto.appToClient.req.ToClientMileageStaDto;
import com.swd.ljdw.location.entity.dto.appToClient.req.ToClientOverSpeedDetailDto;
import com.swd.ljdw.location.entity.dto.appToClient.req.ToClientPosStaDto;
import com.swd.ljdw.location.entity.dto.appToClient.req.ToClientStopDetailDto;
import com.swd.ljdw.location.entity.dto.appToClient.res.ClientTrackRangeVo;
import com.swd.ljdw.location.entity.dto.appToClient.res.ToClientCarPosVo;
import com.swd.ljdw.location.entity.dto.appToClient.res.ToClientDistanceStaVo;
import com.swd.ljdw.location.entity.dto.appToClient.res.ToClientMileageDetailVo;
import com.swd.ljdw.location.entity.dto.appToClient.res.ToClientMileageStaVo;
import com.swd.ljdw.location.entity.dto.appToClient.res.ToClientOverSpeedDetailVo;
import com.swd.ljdw.location.entity.dto.appToClient.res.ToClientPosStaVo;
import com.swd.ljdw.location.entity.dto.appToClient.res.ToClientPosWeeklyVo;
import com.swd.ljdw.location.entity.dto.appToClient.res.ToClientStopDetailVo;
import com.swd.ljdw.location.entity.dto.position.ToClientPositionHistoryDto;
import com.swd.ljdw.location.entity.dto.third.PagableVO;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.po.PositionTotalArchive;
import com.swd.ljdw.location.entity.po.ToClientPosition;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.service.ClientFunctionLevelService;
import com.swd.ljdw.location.service.MileageService;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.service.PositionTotalArchiveService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.ToClientPositionService;
import com.swd.ljdw.location.util.BeanUtil;
import com.swd.ljdw.location.util.DateTimeUtil;
import com.swd.ljdw.location.util.HistoryFilterUtil;
import com.swd.ljdw.location.util.ListUtils;
import com.swd.ljdw.location.util.PositionBusinessUtil;
import com.swd.ljdw.location.util.StringUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @Description C端APP-位置
 * @Author ZCone
 * @Since 2022/11/12 11:13
 */
@Service
public class ToClientPositionServiceImpl implements ToClientPositionService {

    @Autowired
    private CarService carService;
    @Autowired
    private PositionService positionService;

    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;
    @Autowired
    private ClientFunctionLevelService clientFunctionLevelService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private MileageService mileageService;

    @Override
    public ToClientCarPosVo getTotalMileage(Long carId, ToClientUser toClientUser) {
        TodayMileageVo todayMileageVo = new TodayMileageVo();
        String todayMileageKey = RedisConstant.TODAY_MILEAGE_PREFIX + carId;
        String val = redisService.get(todayMileageKey);
        if (CharSequenceUtil.isBlank(val)) {
            Integer todayMileageDb = mileageService.getTodayMileage(carId, toClientUser.getTimeZoneSecond());
            todayMileageDb = Optional.ofNullable(todayMileageDb).orElse(0);
            todayMileageVo.setTodayMileage(todayMileageDb);
            //过期时间为10分钟
            redisService.setNx(todayMileageKey, String.valueOf(todayMileageDb), 10, TimeUnit.MINUTES);
        } else {
            todayMileageVo.setTodayMileage(Integer.parseInt(val));
        }
        // 今日里程
//        int todayMileages = positionService.getTodayMileage(carId, toClientUser.getUserType(), toClientUser.getUserId(), toClientUser.getTimeZoneSecond());
        // 总里程（取归档数据）
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
        int todayMileages = Objects.nonNull(todayMileageVo) ? Optional.ofNullable(todayMileageVo.getTodayMileage()).orElse(0) : 0;
        int totalArchiveMileages = Objects.nonNull(positionTotalArchive) ? Optional.ofNullable(positionTotalArchive.getMileages()).orElse(0) : 0;
        int totalMileages = todayMileages + totalArchiveMileages;
        ToClientCarPosVo carPosVo = new ToClientCarPosVo();
        carPosVo.setTodayMileages(todayMileages);
        carPosVo.setTotalMileages(totalMileages);
        return carPosVo;
    }

    @Override
    public ToClientPosWeeklyVo getMileageDetailByWeek(Long carId, ToClientUser toClientUser) {

        // 默认取当地时区所在周的UTC时间
        String startTime = DateTimeUtil.getUTCFirstDayOfWeek(toClientUser.getTimeZoneSecond());
        String endTime = DateTimeUtil.getUTCNowTime();
        List<MileageDaySta> mileageDayStas = positionService.mileageStaByDay(carId, startTime, endTime, toClientUser.getTimeZoneSecond());
        Map<String, Integer> mileageDayStaMap = new HashMap<>();
        for (MileageDaySta mileageDaySta : mileageDayStas) {
            mileageDayStaMap.put(mileageDaySta.getDay(), mileageDaySta.getMileage());
        }

        ToClientPosWeeklyVo posWeeklyVo = new ToClientPosWeeklyVo();
        List<Integer> mileageList = new LinkedList<>();
        // 根据所传时间获取所在周的一周的日期并逐个设置里程数
        List<String> allDaysInWeek = DateTimeUtil.getAllDaysInWeek(DateTimeUtil.getNowTime(toClientUser.getTimeZoneSecond()));
        for (String day : allDaysInWeek) {
            Integer mileage = mileageDayStaMap.get(day);
            if (Objects.nonNull(mileage)) {
                mileageList.add(mileage);
            } else {
                mileageList.add(0);
            }
        }
        posWeeklyVo.setMileage(mileageList);
        return posWeeklyVo;
    }

    @Override
    public List<ToClientPosition> replayTrack(ToClientUser userToken, ToClientPositionHistoryDto toClientPositionHistoryDto) {
        String startTime = toClientPositionHistoryDto.getStartTime();
        String endTime = toClientPositionHistoryDto.getEndTime();
        Integer mapType = toClientPositionHistoryDto.getMapType();
        Long carId = toClientPositionHistoryDto.getCarId();
        Integer pointType = Objects.isNull(toClientPositionHistoryDto.getPointType()) ? null : toClientPositionHistoryDto.getPointType();
        List<Integer> pointTypes = CollUtil.isEmpty(toClientPositionHistoryDto.getPointTypes()) ? null : toClientPositionHistoryDto.getPointTypes();

        CarDto car = carService.getByCarId(carId);
        Assert.notNull(car, DetailedErrorType.DATA_NOT_EXISTS);

        endTime = DateTimeUtil.getCorrectTime(endTime);
        startTime = DateTimeUtil.getCorrectTime(startTime);

        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 套餐等级判定
        Long setMealDays = DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), DateTimeUtil.addHours(startTime, 8));
        // 1.标准版 2.会员版 3.白金版
        // 获取轨迹可查范围
        ClientTrackRangeVo trackRangeVo = clientFunctionLevelService.getTrackUsedDay(carId);
        Integer trackUsedDay = trackRangeVo.getTrackUsedDay();

        if (trackUsedDay != null && setMealDays > trackUsedDay) {
            throw new BaseException(DetailedErrorType.NO_FUNCTION_PERMISSION);
        }
        if (trackUsedDay == null && setMealDays > 1) {
            throw new BaseException(DetailedErrorType.NO_FUNCTION_PERMISSION);
        }
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        // 查询轨迹
        List<Position> positions = positionService.getByImeiAndTime(car.getImei(), startTime, endTime, mapType);
        if (Objects.nonNull(pointType)) {
            positions = HistoryFilterUtil.filterPositionByPointType(positions, pointType);
        } else if (CollUtil.isNotEmpty(pointTypes)) {
            positions = HistoryFilterUtil.filterPositionByPointTypes(positions, pointTypes);
        }
        List<Position> trackPositions = HistoryFilterUtil.filterPosition(toClientPositionHistoryDto.getFilter(), car.getMachineType(), positions, toClientPositionHistoryDto.getInterval(), false);

        if (trackPositions == null || trackPositions.size() == 0) {
            return new ArrayList<ToClientPosition>(0);
        }

        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(trackPositions, car.getMachineType());

        //S116-B过滤连续速度为0的定位点，只保留第一个
        PositionBusinessUtil.filterStillPosition(trackPositions, car.getMachineType());

        List<ToClientPosition> toClientPositionList = BeanUtil.copyToList(trackPositions, ToClientPosition.class);
        return toClientPositionList;
    }

    /**
     * 获取设备轨迹
     *
     * @param toClientPositionHistoryDto 参数
     * @return
     */
    @Override
    public List<ToClientPosition> getReplayTrack(ToClientPositionHistoryDto toClientPositionHistoryDto) {
        String startTime = toClientPositionHistoryDto.getStartTime();
        String endTime = toClientPositionHistoryDto.getEndTime();
        Integer mapType = toClientPositionHistoryDto.getMapType();
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        Integer pointType = Objects.isNull(toClientPositionHistoryDto.getPointType()) ? null : toClientPositionHistoryDto.getPointType();
        Long carId = toClientPositionHistoryDto.getCarId();
        List<Integer> pointTypes = CollectionUtils.isEmpty(toClientPositionHistoryDto.getPointTypes()) ? null : toClientPositionHistoryDto.getPointTypes();
        CarDto car = carService.getByCarId(carId);
        if (car == null) {
            return new ArrayList<>(0);
        }
        // 查询轨迹
        List<Position> positions = positionService.getByImeiAndTime(car.getImei(), startTime, endTime, mapType);
        if (Objects.nonNull(pointType)) {
            positions = HistoryFilterUtil.filterPositionByPointType(positions, pointType);
        } else if (CollectionUtils.isNotEmpty(pointTypes)) {
            positions = HistoryFilterUtil.filterPositionByPointTypes(positions, pointTypes);
        }
        List<Position> trackPositions = HistoryFilterUtil.filterPosition(toClientPositionHistoryDto.getFilter(), car.getMachineType(), positions, toClientPositionHistoryDto.getInterval(), false);

        if (trackPositions == null || trackPositions.size() == 0) {
            return new ArrayList<>(0);
        }

        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(trackPositions, car.getMachineType());

        //S116-B过滤连续速度为0的定位点，只保留第一个
        PositionBusinessUtil.filterStillPosition(trackPositions, car.getMachineType());

        return BeanUtil.copyToList(trackPositions, ToClientPosition.class);
    }

    @Override
    public PageVO<ToClientDistanceStaVo> distanceSta(ToClientDistanceStaDto toClientDistanceStaDto) {
        DistanceStaReqDto distanceStaDto = BeanUtil.copyToEntity(toClientDistanceStaDto, DistanceStaReqDto.class);
        PageVO<DistanceStaResDto> pageVO = positionService.distanceSta(distanceStaDto, 31);
        List<ToClientDistanceStaVo> list= BeanUtil.copyToList(pageVO.getData(), ToClientDistanceStaVo.class);
        PageVO<ToClientDistanceStaVo> result=new PageVO<>();
        result.setTotal(pageVO.getTotal());
        result.setData(list);
        return result;
    }


    private void pointTypeCustom(List<Position> positionList, Integer machineType) {
        if (!Objects.equals(machineType, MachineTypeID.S13B) || CollectionUtils.isEmpty(positionList)) {
            return;
        }

        for (Position position : positionList) {
            String pointTypeDes = PositionBusinessUtil.pointTypeDesCustom(machineType, position.getPointType());
            if (StringUtil.isNotBlank(pointTypeDes)) {
                position.setPointTypeDes(pointTypeDes);
            }

        }
    }

    @Override
    public ToClientPosStaVo getStaOverviewData(ToClientPosStaDto posStaDto, ToClientUser toClientUser,TokenUser tokenUser) {
        Long userId = posStaDto.getUserId();
        Long groupId = posStaDto.getGroupId();
        String startTime = posStaDto.getStartTime();
        String endTime = posStaDto.getEndTime();

        Long diffDays = DateTimeUtil.diffDays(posStaDto.getEndTime(), posStaDto.getStartTime());
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        posStaDto.setUserId(posStaDto.getUserId() == null ? toClientUser.getUserId() : posStaDto.getUserId());

        List<CarDto> cars = new ArrayList<>();
        DataStatisticDto data = new DataStatisticDto();
        Integer count = 0;
        Double totalMileage = 0.0;
        Integer speeds = 0;
        Integer stops = 0;

        if (!toClientUser.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
            List<CarDto> carList = carService.queryByUserIdAndGroupIdPage(userId, groupId);
            //仅查询已激活的设备
            carList.forEach(car -> {
                if (car.getActiveTime() != null) {
                    cars.add(car);
                }
            });
        } else {
            CarDto car = carService.getByCarId(userId);
            if (car != null) {
                count = 1;
                cars.add(car);
            }
        }
        data.setCount(count);
        ListUtils sutil = new ListUtils();
        List<List<CarDto>> AllCars = sutil.subListByContion(cars, 60);
        for (List<CarDto> subCars : AllCars) {
            List<StatusStaOverview> staOverviews = positionService.getStaOverviewDataV2(tokenUser,subCars, startTime, endTime, diffDays);
            for (StatusStaOverview staOverview : staOverviews) {
                totalMileage += staOverview.getMileage() / 1000D;
                speeds += staOverview.getOverSpeedCount();
                stops += staOverview.getStopCount();
            }
        }

        data.setSpeeds(speeds);
        data.setStops(stops);
        data.setTotalMileage(totalMileage);
        ToClientPosStaVo posStaVo = BeanUtil.copyToEntity(data, ToClientPosStaVo.class);
        return posStaVo;
    }

    @Override
    public ToClientMileageStaVo getMileageSta(ToClientMileageStaDto mileageStaDto) {
        Long carId = mileageStaDto.getCarId();
        String startTime = mileageStaDto.getStartTime();
        String endTime = mileageStaDto.getEndTime();
        TokenUser user = mileageStaDto.getUser();

        MileageData data = positionService.mileageStaData(carId, startTime, endTime, user);
        ToClientMileageStaVo mileageStaVo = BeanUtil.copyToEntity(data, ToClientMileageStaVo.class);
        return mileageStaVo;
    }

    @Override
    public List<ToClientMileageDetailVo> getMileageDetail(ToClientMileageStaDto mileageStaDto, TokenUser toClientUser) {
        Long carId = mileageStaDto.getCarId();
        String startTime = mileageStaDto.getStartTime();
        String endTime = mileageStaDto.getEndTime();

        List<MileageDaySta> mileageDayStas = positionService.mileageStaByDay(carId, startTime, endTime, toClientUser.getTimeZone());
        List<ToClientMileageDetailVo> mileageDetailVos = BeanUtil.copyToList(mileageDayStas, ToClientMileageDetailVo.class);
        return mileageDetailVos;
    }

    @Override
    public ToClientOverSpeedDetailVo getOverSpeedDetail(ToClientOverSpeedDetailDto overSpeedDetailDto) {
        Long carId = overSpeedDetailDto.getCarId();
        String startTime = overSpeedDetailDto.getStartTime();
        String endTime = overSpeedDetailDto.getEndTime();
        Integer rowCount = overSpeedDetailDto.getRowCount();
        Integer pageNO = overSpeedDetailDto.getPageNO();
        Integer mapType = overSpeedDetailDto.getMapType();
        OverSpeedStaResDto overSpeedSta = positionService.getOverSpeed(carId, startTime, endTime, rowCount, pageNO, mapType);
        ToClientOverSpeedDetailVo overSpeedDetailVo = BeanUtil.copyToEntity(overSpeedSta, ToClientOverSpeedDetailVo.class);
        return overSpeedDetailVo;
    }

    @Override
    public ToClientStopDetailVo getStopDetail(ToClientStopDetailDto stopDetailDto) {
        Long carId = stopDetailDto.getCarId();
        String startTime = stopDetailDto.getStartTime();
        String endTime = stopDetailDto.getEndTime();
        Boolean acc = stopDetailDto.getAcc();
        Integer rowCount = stopDetailDto.getRowCount();
        Integer pageNO = stopDetailDto.getPageNO();
        Integer stopInterval = stopDetailDto.getStopInterval();
        Integer mapType = stopDetailDto.getMapType();

        PagableVO<StopDetail> pagableVO = positionService.getStopDetail(carId, startTime, endTime, acc, rowCount, pageNO, stopInterval, mapType);
        ToClientStopDetailVo stopDetailVo = new ToClientStopDetailVo();
        stopDetailVo.setStopDetails(pagableVO.getData());
        stopDetailVo.setTotal(pagableVO.getTotal());
        return stopDetailVo;
    }
}
