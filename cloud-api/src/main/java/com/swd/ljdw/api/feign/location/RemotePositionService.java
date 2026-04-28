package com.swd.ljdw.api.feign.location;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.RemoteExportResListDto;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsDto;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsVo;
import com.swd.ljdw.api.pojo.device.OilStaReq;
import com.swd.ljdw.api.pojo.device.RemoteGroupByCarSta;
import com.swd.ljdw.api.pojo.device.RemotePositionArchive;
import com.swd.ljdw.api.pojo.general.ExportResult;
import com.swd.ljdw.api.pojo.general.PositionDistance;
import com.swd.ljdw.api.pojo.general.qimen.RemoteImeiTrail;
import com.swd.ljdw.api.pojo.location.api.Position;
import com.swd.ljdw.api.pojo.location.api.RemoteZiSonCarDTO;
import com.swd.ljdw.api.pojo.location.api.RemoteZiSonCarVO;
import com.swd.ljdw.api.pojo.location.business.RemoteTrancePathDto;
import com.swd.ljdw.api.pojo.location.mileage.*;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.PositionHistoryReqDto;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceReq;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceResult;
import com.swd.ljdw.api.pojo.location.position.RemotePositionHistoryVO;
import com.swd.ljdw.api.pojo.location.position.RemoteTaskDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteOilOverViewDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteOilOverViewVo;
import com.swd.ljdw.api.pojo.location.statistics.RemoteStopDetailDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteStopDetailVo;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The interface Remote positon service.
 *
 * @Description
 * @Author ZCone
 * @Since 2023 /8/23 14:43
 */
@FeignClient(name = ServiceName.LOCATION_SERVICE, path = RemotePositionService.PATH)
public interface RemotePositionService {

    /**
     * The constant PATH.
     */
    String PATH = "/position";

    @PostMapping("/exportNeedAddress")
    JsonResult<Boolean> exportNeedAddress(@RequestBody TokenUser userDtoToken);

    /**
     * 获取轨迹
     *
     * @param reqDto 搜索设备入参
     * @return the json result
     */
    @PostMapping("/queryHistory")
    JsonResult<List<PositionDto>> queryHistory(@SpringQueryMap PositionHistoryReqDto reqDto);
    
    /**
     * 获取轨迹
     *
     * @param reqDto 搜索设备入参
     * @return the json result
     */
    @PostMapping("/queryHistoryFeign")
    JsonResult<List<PositionDto>> queryHistoryFeign(@SpringQueryMap PositionHistoryReqDto reqDto);
    
    @PostMapping("/getStopDetailExportFeign")
    JsonResult<ExportResult> getStopDetailExportFeign(
            @RequestParam(value = "carId") Long carId,
            @RequestParam(value = "startTime") String startTime,
            @RequestParam(value = "endTime") String endTime,
            @RequestParam(value = "acc", required = false) Boolean acc,
            @RequestParam(value = "stopInterval", required = false) Integer stopInterval,
            @RequestParam(value = "mapType", required = false) Integer mapType,
            @RequestBody TokenUser user
    );
    
    @GetMapping("/getTodayMileage")
    JsonResult<Integer> getTodayMileage(@RequestParam(value = "carId") Long carId, @RequestParam(value = "timeZoneSecond") Integer timeZoneSecond);

    @PostMapping("/deleteByImei")
    public JsonResult<Integer> deleteByImei(@RequestParam(value = "imei") String imei);

    @GetMapping("/getByImeiAndTime")
    JsonResult<List<PositionDto>> getByImeiAndTime(@RequestParam(value = "imei") String imei, @RequestParam(value = "startTime") String startTime,
                                                   @RequestParam(value = "endTime") String endTime, @RequestParam(value = "mapType", required = false) Integer mapType);

    @ApiOperation("轨迹绘制获取线路")
    @PostMapping("/getTracePath")
    JsonResult<List<PositionDto>> getTracePath(@RequestBody RemoteTrancePathDto remoteTrancePathDto);

    @ApiOperation("超速统计")
    @PostMapping("/overSpeedCountStaByDay")
    List<MileageDaySta> overSpeedCountStaByDay(@RequestParam("imei") String imei,@RequestParam("startTime") String startTime,@RequestParam("endTime") String endTime,@RequestParam("timeZoneSecond") Integer timeZoneSecond);

    @PostMapping("/mileageStaByDayFeign")
    JsonResult<List<MileageDaySta>> mileageStaByDayFeign(@RequestBody RemoteMileageStaByDayDto dto);

    @PostMapping("/getStopDetailFeign")
    JsonResult<List<RemoteStopDetailVo>> getStopDetailFeign(@RequestBody RemoteStopDetailDto dto);

    @PostMapping("/getStaOverviewDataFeign")
    JsonResult<List<StatusStaOverview>> getStaOverviewDataFeign(@RequestBody StatusStaOverviewReqDto dto);

    /**
     * @Deprecated 充电统计接口迁移至alarm-service，feign接口替换成：
     * com.swd.ljdw.api.feign.alarm.RemoteCarPowerStatisticsService#getCarPowerStatisticsByImei(java.lang.Long, java.lang.String, java.lang.String, java.lang.Integer)
     */
    @Deprecated
    @PostMapping("/getCarPowerStatisticsByImei")
    JsonResult<List<RemoteCarPowerStatisticsVo>> getCarPowerStatisticsByImei(@RequestBody RemoteCarPowerStatisticsDto dto);
    
    @PostMapping("/queryTemperatureFeign")
    JsonResult<List<PositionDto>> queryTemperature(@RequestBody RemotePositionHistoryVO positionHistoryVO);

    @PostMapping("/getMileageStaByZiSon")
    List<RemoteZiSonCarVO> getMileageStaByZiSon(@RequestBody RemoteZiSonCarDTO remoteZiSonCarDTO);
    
    @PostMapping("/mileageDayStaFeign")
    JsonResult<List<MileageDaySta>> mileageDayStaFeign(@RequestParam("imei") String imei,
                                                       @RequestParam("startTime") String startTime,
                                                       @RequestParam("endTime") String endTime,
                                                       @RequestParam("timeZoneSecond") int timeZoneSecond);
    
    @PostMapping("/batchGetImeiTrailFeign")
    JsonResult<List<RemoteImeiTrail>> batchGetImeiTrailFeign(@RequestParam("imeiList") Set<String> imeiList,
                                                             @RequestParam("startTime") String startTime,
                                                             @RequestParam("endTime") String endTime,
                                                             @RequestParam("mapType") Integer mapType,
                                                             @RequestParam("filter") Boolean filter);
    
    @GetMapping("/getTaoBaoPositionFegin")
    JsonResult<List<PositionDto>> getTaoBaoPositionFegin(@RequestParam("imei") String imei,
                                                         @RequestParam("startTime") String startTime,
                                                         @RequestParam("endTime") String endTime);

    /**
     * 仅用于分享时查询(分享查询时缺少token信息，无法通过com.swd.ljdw.api.feign.location.RemotePositionService#queryHistory(com.swd.ljdw.api.pojo.location.position.PositionHistoryReqDto)查询)
     * @param reqDto
     * @return
     */
    @PostMapping("/queryHistoryForShare")
    JsonResult<List<PositionDto>> queryHistoryForShare(@RequestBody PositionHistoryReqDto reqDto);
    
    @PostMapping("/distanceStaFeign")
    JsonResult<List<DistanceStaResDto>> distanceStaFeign(@RequestBody DistanceStaReqDto distanceStaDto);

    @PostMapping("/handleTask")
    JsonResult<Void> handleTask(@RequestBody RemoteTaskDto taskDto);

    @PostMapping("/queryHistoryData")
    JsonResult<RemoteHistoryTraceResult> queryHistoryData(@RequestBody RemoteHistoryTraceReq historyTraceReq);

    @GetMapping("/getOverSpeedForApi")
    JsonResult<List<PositionDto>> getOverSpeedForApi(@RequestParam(value = "carId", required = false) Long carId,
                                                     @RequestParam(value = "startTime") String startTime,
                                                     @RequestParam(value = "endTime") String endTime,
                                                     @RequestParam(value = "rowCount", defaultValue = "20") Integer rowCount,
                                                     @RequestParam(value = "pageNO", defaultValue = "1") Integer pageNO,
                                                     @RequestParam(value = "mapType", defaultValue = "1") Integer mapType);

    @GetMapping("/mileageStaDataForApi")
    JsonResult<MileageData> mileageStaDataForApi(@RequestParam(value = "carId", required = false) Long carId,
                                                 @RequestParam(value = "startTime") String startTime,
                                                 @RequestParam(value = "endTime") String endTime);
    
    @GetMapping("/mileageStaFeign")
    JsonResult<RemoteMileageStaDto> mileageStaFeign(@RequestParam(value = "carId", required = false) Long carId,
                                                    @RequestParam(value = "imei") String imei);
    
    @GetMapping("/getStaOverviewFeign")
    JsonResult<List<StatusStaOverview>> getStaOverviewFeign(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "startTime") String startTime,
            @RequestParam(value = "endTime") String endTime,
            @RequestParam(value = "rowCount", required = false) Integer rowCount,
            @RequestParam(value = "pageNO", required = false) Integer pageNO,
            @RequestParam(value = "groupId", required = false) Integer groupId);

    @PostMapping("/getStaOilFeign")
    JsonResult<com.swd.ljdw.api.pojo.device.OilStaBo> getStaOilFeign(@RequestBody OilStaReq req, @RequestParam(value = "timeZoneSecond") Integer timeZoneSecond);

    @GetMapping("/getMileageImeiStaFeign")
    JsonResult<List<RemoteGroupByCarSta>> getMileageImeiStaFeign(
            @RequestParam(value = "imeis") List<String> imeis,
            @RequestParam(value = "afterArchiveStart") String afterArchiveStart,
            @RequestParam(value = "afterArchiveEnd") String afterArchiveEnd
    );

    @GetMapping("/getOverSpeedGroupByImeiFeign")
    JsonResult<List<RemoteGroupByCarSta>> getOverSpeedGroupByImeiFeign(
            @RequestParam(value = "imeis") List<String> imeis,
            @RequestParam(value = "afterArchiveStart") String afterArchiveStart,
            @RequestParam(value = "afterArchiveEnd") String afterArchiveEnd
    );

    @GetMapping("/getArchiveByImeisFeign")
    JsonResult<List<RemotePositionArchive>> getArchiveByImeisFeign(
            @RequestParam(value = "imeis") List<String> imeis,
            @RequestParam(value = "afterArchiveStart") String afterArchiveStart,
            @RequestParam(value = "afterArchiveEnd") String afterArchiveEnd
    );

    @PostMapping("/getByMapWithTimeOut5Feign")
    JsonResult<List<PositionDto>> getByMapWithTimeOut5Feign(@RequestBody Map<String, Object> params);

    @PostMapping("/mileageImeiStaFeign")
    JsonResult<List<RemoteGroupByCarSta>> mileageImeiStaFeign(@RequestBody List<PositionDto> positionsDB);

    @GetMapping("/getByImeiAndTimeCountFeign")
    JsonResult<Integer> getByImeiAndTimeCountFeign(
            @RequestParam(value = "imei") String imei,
            @RequestParam(value = "startTime") String startTime,
            @RequestParam(value = "endTime") String endTime,
            @RequestParam(value = "mapType", required = false) Integer mapType);

    @GetMapping("/getSeqPageByImeiAndTimeFeign")
    JsonResult<List<PositionDto>> getSeqPageByImeiAndTimeFeign(
            @RequestParam(value = "imei") String imei,
            @RequestParam(value = "startTime") String startTime,
            @RequestParam(value = "endTime") String endTime,
            @RequestParam(value = "mapBaidu", required = false) Integer mapBaidu,
            @RequestParam(value = "offset") Integer offset,
            @RequestParam(value = "pageSize") Integer pageSize
    );


    @GetMapping("/getLoadLastPositionByImeiFeign")
    JsonResult<PositionDto> getLoadLastPositionByImeiFeign(@RequestParam(value = "imei") String imei);

    @GetMapping("/getLoadListByImeiAndTimeFeign")
    JsonResult<List<PositionDto>> getLoadListByImeiAndTimeFeign(@RequestParam(value = "imei") String imei,
                                                                @RequestParam(value = "startTime") String startTime,
                                                                @RequestParam(value = "endTime") String endTime,
                                                                @RequestParam(value = "mapType") Integer mapType,
                                                                @RequestParam(value = "offset", required = false) Integer offset,
                                                                @RequestParam(value = "pageSize", required = false) Integer pageSize);

    @GetMapping("/getBluetoothLoadListFeign")
    JsonResult<List<PositionDto>> getBluetoothLoadListFeign(@RequestParam(value = "imei") String imei,
                                                            @RequestParam(value = "mac") String mac,
                                                            @RequestParam(value = "startTime") String startTime,
                                                            @RequestParam(value = "endTime") String endTime,
                                                            @RequestParam(value = "mapType") Integer mapType,
                                                            @RequestParam(value = "offset", required = false) Integer offset,
                                                            @RequestParam(value = "pageSize", required = false) Integer pageSize);

    @GetMapping("/getCountByImeiAndTimeFeign")
    JsonResult<Integer>  getCountByImeiAndTimeFeign(@RequestParam(value = "imei") String imei,
                                                           @RequestParam(value = "startTime") String startTime,
                                                           @RequestParam(value = "endTime") String endTime,
                                                           @RequestParam(value = "mapType") Integer mapType);

    @PostMapping("/getRemoteOilOverView")
    JsonResult<RemoteOilOverViewVo> getRemoteOilOverView(@RequestBody RemoteOilOverViewDto reqDto);

    @GetMapping(value = "/getStaOverviewExportFeign")
    JsonResult<RemoteExportResListDto> getStaOverviewExportFeign(@RequestParam(value = "entId") Long entId,
                                                                 @RequestParam(value = "groupId", defaultValue = "0") Long groupId,
                                                                 @RequestParam(value = "startTime") String startTime,
                                                                 @RequestParam(value = "endTime") String endTime);

    @GetMapping(value = "/mileageStaByDayExportFeign")
    JsonResult<RemoteExportResListDto> mileageStaByDayExportFeign(@RequestParam(value = "token",required = false) String token,
                                                                  @RequestParam(value = "carId") Long carId,
                                                                  @RequestParam(value = "startTime") String startTime,
                                                                  @RequestParam(value = "endTime") String endTime);

    @GetMapping(value = "/getOverSpeedDetailFeign")
    JsonResult<List<Position>> getOverSpeedDetailFeign(@RequestParam(value = "token",required = false) String token,
                                                       @RequestParam(value = "carId") Long carId,
                                                       @RequestParam(value = "startTime") String startTime,
                                                       @RequestParam(value = "endTime") String endTime,
                                                       @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize,
                                                       @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                       @RequestParam(value = "mapType", defaultValue = "1") Integer mapType);

    @GetMapping(value = "/getOverSpeedDetailExportFeign")
    JsonResult<RemoteExportResListDto> getOverSpeedDetailExportFeign(@RequestParam(value = "token",required = false) String token,
                                                                     @RequestParam(value = "carId") Long carId,
                                                                     @RequestParam(value = "startTime") String startTime,
                                                                     @RequestParam(value = "endTime") String endTime,
                                                                     @RequestParam(value = "mapType", defaultValue = "1") Integer mapType);

    @RequestMapping(value = "/distanceStaExportFeign", method = {RequestMethod.GET})
    JsonResult<RemoteExportResListDto> distanceStaExportFeign(@RequestParam(value = "carId") Long carId,
                                                              @RequestParam(value = "startTime") String startTime,
                                                              @RequestParam(value = "endTime") String endTime,
                                                              @RequestParam(value = "intervalTime") Long intervalTime,
                                                              @RequestParam(value = "mileage") Integer mileage,
                                                              @RequestParam(value = "driveTime") Integer driveTime);

    @GetMapping("/getByImeiAndTimeForDistanceSta")
    JsonResult<List<PositionDistance>> getByImeiAndTimeForDistanceSta(@RequestParam(value = "imei") String imei, @RequestParam(value = "startTime") String startTime,
                                                                      @RequestParam(value = "endTime") String endTime,
                                                                      @RequestParam(value = "mapType", required = false) Integer mapType,
                                                                      @RequestParam(value = "columnType", required = false) Integer columnType);

    @GetMapping("/distanceStaV2")
    JsonResult<List<DistanceStaResV2Dto>> distanceStaV2(@RequestBody DistanceStaReqV2Dto distanceStaReqDto);


    @GetMapping("/getOldTimePosition")
    JsonResult<PositionDto> getOldTimePosition(@RequestParam(value = "imei") String imei);

}
