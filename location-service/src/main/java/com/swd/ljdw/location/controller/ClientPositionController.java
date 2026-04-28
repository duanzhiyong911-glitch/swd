package com.swd.ljdw.location.controller;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.location.RemoteClientPositionService;
import com.swd.ljdw.api.pojo.location.business.OverSpeedStaResDto;
import com.swd.ljdw.api.pojo.location.business.StopDetailReqDto;
import com.swd.ljdw.api.pojo.location.business.StopDetailResDto;
import com.swd.ljdw.api.pojo.location.mileage.CarMileageStaMore;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaReqDto;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResDto;
import com.swd.ljdw.api.pojo.location.mileage.MileageData;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.api.pojo.location.mileage.StatisticDriveSapnDto;
import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverview;
import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverviewReqDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.TrackParamDto;
import com.swd.ljdw.api.pojo.location.position.TrackPoint;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.convertor.PositionConvertor;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.feign.dto.DeviceDto;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.feign.service.DeviceService;
import com.swd.ljdw.location.service.MileageService;
import com.swd.ljdw.location.service.PhonePositionHandlerService;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.util.ValidatorUtils;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @Description feign服务调用提供方-位置service
 * @Author ZCone
 * @Since 2023/4/13 19:08
 */
@RestController
@RequestMapping("/web/position")
public class ClientPositionController extends AbstractController implements RemoteClientPositionService {

    @Autowired
    private PositionService positionService;

    @Autowired
    private CarService carService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private PhonePositionHandlerService phonePositionHandlerService;

    @Autowired
    private MileageService mileageService;

    @Override
    @GetMapping("/getByImeiAndTime")
    public JsonResult<List<PositionDto>> getByImeiAndTime(@RequestParam String imei, @RequestParam String startTime, @RequestParam String endTime, @RequestParam Integer mapType) {
        List<Position> byImeiAndTime = positionService.getByImeiAndTime(imei, startTime, endTime, mapType);
        List<PositionDto> positionDtos = PositionConvertor.INSTANCE.toDtoList(byImeiAndTime);
        return JsonResponseUtil.succ(positionDtos);
    }

    @Override
    @PostMapping("/statisticDriveSapn")
    public JsonResult<List<CarMileageStaMore>> statisticDriveSapn(@RequestBody StatisticDriveSapnDto statisticDriveSapnDto) {
        List<CarMileageStaMore> carMileageStaMores = positionService.statisticDriveSpanFeign(statisticDriveSapnDto.getCarId(), statisticDriveSapnDto.getTimeSpans(),
                statisticDriveSapnDto.getIntervalTime());
        return JsonResponseUtil.succ(carMileageStaMores);    }

    @Override
    @PostMapping("/getStopDetail")
    public JsonResult<StopDetailResDto> getStopDetail(@RequestBody StopDetailReqDto stopDetailReqDto) {
        StopDetailResDto stopDetailFeign = positionService.getStopDetailFeign(stopDetailReqDto.getCarId(), stopDetailReqDto.getStartTime(),
                stopDetailReqDto.getEndTime(), stopDetailReqDto.getAcc(), stopDetailReqDto.getRowCount(),
                stopDetailReqDto.getPageNO(), stopDetailReqDto.getStopInterval(), stopDetailReqDto.getMapType());
        return JsonResponseUtil.succ(stopDetailFeign);    }

    @Override
    @GetMapping("/existsByTime")
    public JsonResult<List<String>> existsByTime(@RequestParam Long carId, @RequestParam String times) {
        TokenUser tokenUser = getTokenUser();
        List<String> strings = positionService.existsByTime(carId, times, tokenUser);
        return JsonResponseUtil.succ(strings);
    }

    @Override
    @PostMapping("/distanceStaCount")
    public JsonResult<Integer> distanceStaCount(@RequestBody DistanceStaReqDto distanceStaReqDto) {
        Integer integer = positionService.distanceStaCountFeign(distanceStaReqDto);
        return JsonResponseUtil.succ(integer);
    }

    @Override
    @PostMapping("/distanceSta")
    public JsonResult<List<DistanceStaResDto>> distanceStaFeign(@RequestBody DistanceStaReqDto distanceStaReqDto) {
        List<DistanceStaResDto> distanceStaResDtos = positionService.distanceStaFeign(distanceStaReqDto);
        return JsonResponseUtil.succ(distanceStaResDtos);
    }

    @Override
    @PostMapping("/mileageStaData")
    public JsonResult<MileageData> mileageStaData(@RequestParam Long carId, @RequestParam String startTime,
                                                  @RequestParam String endTime, @RequestParam Long userId,
                                                  @RequestParam Integer userType, @RequestParam Integer timeZoneSecond) {
        TokenUser userDto = new TokenUser();
        userDto.setUserId(userId);
        userDto.setUserType(userType);
        userDto.setTimeZone(timeZoneSecond);
        MileageData mileageData = positionService.mileageStaData(carId, startTime, endTime, userDto);
        return JsonResponseUtil.succ(mileageData);
    }

    @Override
    @GetMapping("/getOverSpeed")
    public JsonResult<OverSpeedStaResDto> getOverSpeed(@RequestParam Long carId, @RequestParam String startTime,
                                                       @RequestParam String endTime, @RequestParam Integer rowCount,
                                                       @RequestParam Integer pageNO, @RequestParam Integer mapType) {
        OverSpeedStaResDto overSpeed = positionService.getOverSpeed(carId, startTime, endTime, rowCount, pageNO, mapType);
        return JsonResponseUtil.succ(overSpeed);
    }

    @Override
    @GetMapping("/getTodayMileage")
    public JsonResult<Integer> getTodayMileage(@RequestParam Long carId, @RequestParam Integer userType,
                                               @RequestParam Long userId, @RequestParam Integer timeZoneSecond) {
        int todayMileages = mileageService.getTodayMileage(carId, timeZoneSecond);
        return JsonResponseUtil.succ(todayMileages);
    }
    @Override
    @GetMapping("/mileageStaByDay")
    public JsonResult<List<MileageDaySta>> mileageStaByDay(@RequestParam Integer userType, @RequestParam Long userId,
                                                           @RequestParam Long carId, @RequestParam String startTime,
                                                           @RequestParam String endTime, @RequestParam Integer timeZoneSecond) {
        List<MileageDaySta> mileageDayStas = positionService.mileageStaByDay(carId, startTime, endTime, timeZoneSecond);
        return JsonResponseUtil.succ(mileageDayStas);
    }

    @Override
    @PostMapping("/getStaOverviewData")
    public JsonResult<List<StatusStaOverview>> getStaOverviewData(@RequestBody StatusStaOverviewReqDto reqDto) {
        List<StatusStaOverview> staOverviewData = positionService.getStaOverviewDataV2(getTokenUser(),reqDto.getCars(), reqDto.getStartTime(), reqDto.getEndTime(), reqDto.getDiffDays());
        return JsonResponseUtil.succ(staOverviewData);
    }
    @Override
    @ApiOperation("手机设备-轨迹回放（1.4.0）")
    @PostMapping("/replayTrack")
    public JsonResult<List<TrackPoint>> replayTrack(@RequestBody TrackParamDto params) {
        Integer sceneType = params.getSceneType();
        if(1==sceneType){
            List<TrackPoint> trackPoints = phonePositionHandlerService.replayTrack(params);
            return JsonResponseUtil.succ(trackPoints);
        }else {
            String startTime = params.getStartTime();
            String endTime = params.getEndTime();
            Integer mapType = params.getMapType();
            mapType = Objects.isNull(mapType)?MapConstant.MAP_BAIDU:mapType;
            params.setMapType(mapType);
            /* 校验 */
            Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
            Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
            ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
            //兼容旧版的，deviceId可能为carId
            Long deviceId = params.getDeviceId();
            CarDto car = carService.getByCarId(deviceId);
            if(car!=null){
                String imei = car.getImei();
                DeviceDto deviceDto = deviceService.selectByImei(imei);
                params.setDeviceId(deviceDto.getId());
                params.setSceneType(deviceDto.getSceneType());
            }else {
                DeviceDto deviceDto1 = deviceService.selectById(deviceId);
                params.setDeviceId(deviceId);
                params.setSceneType(deviceDto1.getSceneType());
            }
            List<Position> trackPositions = positionService.queryHistory(params, car);
            if (trackPositions == null || trackPositions.size() == 0) {
                return JsonResponseUtil.succ(new ArrayList<>(0));
            }
            List<TrackPoint> resultList = new ArrayList<>();
            for (Position position : trackPositions) {
                TrackPoint trackPoint = BeanUtil.copyProperties(position, TrackPoint.class);
                trackPoint.setMileage((long)position.getMileage());
                resultList.add(trackPoint);
            }
            return JsonResponseUtil.succ(resultList);
        }

    }
}
