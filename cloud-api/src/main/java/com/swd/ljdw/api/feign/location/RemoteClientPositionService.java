package com.swd.ljdw.api.feign.location;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.location.business.OverSpeedStaResDto;
import com.swd.ljdw.api.pojo.location.business.StopDetailReqDto;
import com.swd.ljdw.api.pojo.location.business.StopDetailResDto;
import com.swd.ljdw.api.pojo.location.mileage.*;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.TrackParamDto;
import com.swd.ljdw.api.pojo.location.position.TrackPoint;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceName.LOCATION_SERVICE, path = RemoteClientPositionService.PATH)
public interface RemoteClientPositionService {
    /**
     * The constant PATH.
     */
    String PATH = "/client/position";

    @GetMapping("/getByImeiAndTime")
    JsonResult<List<PositionDto>> getByImeiAndTime(@RequestParam String imei, @RequestParam String startTime, @RequestParam String endTime, @RequestParam Integer mapType);

    @PostMapping("/statisticDriveSapn")
    public JsonResult<List<CarMileageStaMore>> statisticDriveSapn(@RequestBody StatisticDriveSapnDto statisticDriveSapnDto);


    @PostMapping("/getStopDetail")
    public JsonResult<StopDetailResDto> getStopDetail(@RequestBody StopDetailReqDto stopDetailReqDto);


    @GetMapping("/existsByTime")
    public JsonResult<List<String>> existsByTime(@RequestParam(value = "carId") Long carId,
                                                 @RequestParam(value = "times") String times);


    @PostMapping("/distanceStaCount")
    public JsonResult<Integer> distanceStaCount(@RequestBody DistanceStaReqDto distanceStaReqDto);


    @PostMapping("/distanceSta")
    public JsonResult<List<DistanceStaResDto>> distanceStaFeign(@RequestBody DistanceStaReqDto distanceStaReqDto);


    @PostMapping("/mileageStaData")
    public JsonResult<MileageData> mileageStaData(@RequestParam(value = "carId") Long carId,
                                                  @RequestParam(value = "startTime") String startTime,
                                                  @RequestParam(value = "endTime") String endTime, @RequestParam(value = "userId") Long userId,
                                                  @RequestParam(value = "userType")  Integer userType, @RequestParam(value = "timeZoneSecond") Integer timeZoneSecond);

    @GetMapping("/getOverSpeed")
    public JsonResult<OverSpeedStaResDto> getOverSpeed(@RequestParam(value = "carId") Long carId, @RequestParam(value = "startTime") String startTime, @RequestParam(value = "endTime") String endTime, @RequestParam(value = "rowCount") Integer rowCount, @RequestParam(value = "pageNO") Integer pageNO, @RequestParam(value = "mapType") Integer mapType);


    @GetMapping("/getTodayMileage")
    JsonResult<Integer> getTodayMileage(@RequestParam Long carId, @RequestParam Integer userType,
                                        @RequestParam Long userId, @RequestParam Integer timeZoneSecond);

    @GetMapping("/mileageStaByDay")
    public JsonResult<List<MileageDaySta>> mileageStaByDay(@RequestParam(value = "userType") Integer userType,
                                                           @RequestParam(value = "userId") Long userId, @RequestParam(value = "carId") Long carId,
                                                           @RequestParam(value = "startTime") String startTime, @RequestParam(value = "endTime") String endTime,
                                                           @RequestParam(value = "timeZoneSecond") Integer timeZoneSecond);


    @PostMapping("/getStaOverviewData")
    public JsonResult<List<StatusStaOverview>> getStaOverviewData(@RequestBody StatusStaOverviewReqDto reqDto);

    @ApiOperation("手机设备-轨迹回放（1.4.0）")
    @PostMapping("/replayTrack")
    JsonResult<List<TrackPoint>> replayTrack(@RequestBody TrackParamDto params);
}
