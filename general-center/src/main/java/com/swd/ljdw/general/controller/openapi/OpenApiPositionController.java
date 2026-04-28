package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.pojo.location.api.Position;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.*;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceReq;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.entity.openapi.dto.OpenApiPositionHistoryDto;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiMileageDayStaVo;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiPositionVo;
import com.swd.ljdw.general.service.openapi.OpenApiPositionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Description OpenApiPositionController
 * @Author wangyi
 * @Date 2025-02-14
 */
@RestController
@Slf4j
@Api(value = "开放api点位接口")
@RequestMapping("openapi/position")
public class OpenApiPositionController extends AbstractController {

    @Autowired
    private OpenApiPositionService openApiPositionService;

    /* 查询轨迹 */
    @ApiOperation(value = "查询轨迹", notes = "根据条件查询车辆的历史轨迹信息")
    @ApiImplicitParam(name = "positionHistoryDto", value = "轨迹查询条件", required = true, dataTypeClass = OpenApiPositionHistoryDto.class)
    @RequestMapping(value = "/queryHistory", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<OpenApiPositionVo>> queryHistory(HttpServletRequest request, OpenApiPositionHistoryDto positionHistoryDto) {
        log.info("OpenApiPositionController.queryHistory, request: {}", positionHistoryDto);
        return openApiPositionService.queryHistory(request, positionHistoryDto);
    }

    /* 查询轨迹导出*/
    @ApiOperation(value = "轨迹导出", notes = "根据条件导出车辆的历史轨迹信息")
    @ApiImplicitParam(name = "historyTraceReq", value = "轨迹查询条件", required = true, dataTypeClass = RemoteHistoryTraceReq.class)
    @RequestMapping("/queryHistoryExport")
    public void queryHistoryExport(RemoteHistoryTraceReq historyTraceReq, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        openApiPositionService.queryHistoryExportV2(user, historyTraceReq, response);
    }


    @ApiOperation(value = "里程统计详情", notes = "获取车辆里程统计详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "访问令牌", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "carId", value = "目标设备id", required = true, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "imei", value = "设备IMEI号", required = false, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query")
    })
    @RequestMapping(value = "/mileageStaByDay", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<OpenApiMileageDayStaVo>> mileageStaByDay(String token, Long carId, String imei, String startTime, String endTime) {
        log.info("OpenApiPositionController.mileageStaByDay, request: {}, {}, {}, {}, {}", token, carId, imei, startTime, endTime);
        TokenUser user = getTokenUser();
        return openApiPositionService.mileageStaByDay(carId, imei, startTime, endTime, user.getTimeZone());
    }

    /**
     * 行程统计
     */
    @ApiOperation(value = "行程统计", notes = "根据查询条件统计车辆行驶里程")
    @ApiImplicitParam(name = "DistanceStaDto", value = "DistanceStaDto", required = true, dataTypeClass = DistanceStaReqDto.class)
    @RequestMapping(value = "/distanceSta", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<DistanceStaResDto>> distanceSta(DistanceStaReqDto distanceStaDto) {
        return openApiPositionService.distanceSta(distanceStaDto);
    }

    @ApiOperation(value = "超速详情", notes = "获取车辆在指定时间段内的超速详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", required = false, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "rowCount", value = "每页数量", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "pageNO", value = "当前页数", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataTypeClass = Integer.class, paramType = "query")
    })
    @FunctionVersionCheck(functionId = 1027, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    @RequestMapping(value = "/getOverSpeed", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<PositionDto>> getOverSpeed(String token, Long carId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer mapType) {
        return openApiPositionService.getOverSpeedForApi(carId, startTime, endTime, rowCount, pageNO, mapType);
    }

    /**
     * 今日里程+总里程
     * */
    @ApiOperation("今日里程+总里程")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "目标设备id", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "imei", value = "目标设备imei")
    })
    @GetMapping("/mileageSta")
    public JsonResult<RemoteMileageStaDto> mileageSta(Long carId, String imei){
        return openApiPositionService.mileageSta(carId, imei);
    }

    /**
     * 里程统计总览数据
     */
    @ApiOperation(value = "里程统计总览数据", notes = "获取里程统计总览数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID", required = true, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query")
    })
    @RequestMapping(value = "/mileageStaData", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<MileageData> mileageStaData(String token, Long carId, String startTime, String endTime) {
        return openApiPositionService.mileageStaDataForApi(carId, startTime, endTime);
    }

    /* 停车详情 */
    @ApiOperation(value = "停车详情", notes = "获取指定车辆在指定时间范围内的停车详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token", required = true, dataTypeClass = String.class, paramType = "header"),
            @ApiImplicitParam(name = "carId", value = "车辆ID", required = true, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "acc", value = "acc状态", dataTypeClass = Boolean.class, paramType = "query"),
            @ApiImplicitParam(name = "rowCount", value = "行数", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "pageNO", value = "页码", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "stopInterval", value = "停车间隔", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataTypeClass = Integer.class, paramType = "query")
    })
    @RequestMapping(value = "/getStopDetail", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<StopDetail>> getStopDetail(String token, Long carId, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopInterval, Integer mapType) {
        TokenUser user = getTokenUser();
        /* 校验 */
        Assert.hasLength(startTime, ErrorTranslateCode.STARTTIME_IS_NULL);
        Assert.hasLength(endTime, ErrorTranslateCode.ENDTIME_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(ErrorTranslateCode.TIME_SPAN_ERROR);
        }

        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }

        if (rowCount == null) {
            rowCount = 20;
        }
        if (pageNO == null) {
            pageNO = 1;
        }
        return openApiPositionService.getStopDetail(carId, startTime, endTime, acc, rowCount, pageNO, stopInterval, mapType);
    }

    /* 停车详情导出 */
    @ApiOperation("停车详情导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "设备id"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "acc", value = "是否统计acc"),
            @ApiImplicitParam(name = "stopInterval", value = "停留时长"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/getStopDetailExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void getStopDetailExport(String token, Long carId, String startTime, String endTime, Boolean acc, HttpServletResponse response, Integer stopInterval, Integer mapType) {
        TokenUser userDtoToken = getTokenUser();
        openApiPositionService.getStopDetailExport(carId, startTime, endTime, acc, response, stopInterval, mapType, userDtoToken);
    }

    /* 统计总览 */
    @ApiOperation("统计预览")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "rowCount", value = "每页记录数 defaultValue = 20", dataType = "int", paramType = "query", defaultValue = "20"),
            @ApiImplicitParam(name = "pageNO", value = "当前页数 defaultValue = 1", dataType = "int", paramType = "query", defaultValue = "1"),
            @ApiImplicitParam(name = "groupId", value = "分组ID", dataType = "int", paramType = "query"),
    })
    @RequestMapping(value = "/getStaOverview", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<List<StatusStaOverview>> getStaOverview(String token, Long userId, String startTime, String endTime, @RequestParam(defaultValue = "20") Integer rowCount,
                                                        @RequestParam(defaultValue = "1") Integer pageNO, Integer groupId) {
        if (!DateTimeUtil.isValidDate(startTime) || !DateTimeUtil.isValidDate(endTime)) {
            throw new BaseException(ErrorTranslateCode.INCORRECT_TIME_FORMAT);
        }
        return openApiPositionService.getStaOverview(userId, startTime, endTime, rowCount, pageNO, groupId);
    }

    @ApiOperation("统计总览导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "目标用户编号(默认自身)", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", required = true, dataType = "String"),
            @ApiImplicitParam(name = "groupId", value = "分组，不传则查询所有分组", required = false, dataType = "integer")
    })
    @RequestMapping(value = "/getStaOverviewExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void getStaOverviewExport(String token, Long userId, Long groupId, String startTime, String endTime, HttpServletResponse response) {
        openApiPositionService.getStaOverviewExport(token, userId, groupId, startTime, endTime, response);
    }

    /* 里程详情导出 */
    @ApiOperation(value = "里程详情导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "carId", value = "车辆ID", required = true, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)")
    })
    @RequestMapping(value = "/mileageStaByDayExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void mileageStaByDayExport(String token, Long carId, String startTime, String endTime, HttpServletResponse response) {
        openApiPositionService.mileageStaByDayExport(token, carId, startTime, endTime, response);
    }


    /* 超速详情 */
    @ApiOperation(value = "获取超速详情", notes = "根据车辆id和时间范围获取超速详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "carId", value = "车辆id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "rowCount", value = "每页条数", dataType = "Integer", paramType = "query", defaultValue = "20"),
            @ApiImplicitParam(name = "pageNO", value = "页码", dataType = "Integer", paramType = "query", defaultValue = "1"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", paramType = "query", defaultValue = "1")
    })
    @RequestMapping(value = "/getOverSpeedDetail", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<Position>> getOverSpeedDetail(String token, Long carId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer mapType) {
        return openApiPositionService.getOverSpeedDetail( token,  carId,  startTime,  endTime,  rowCount,  pageNO,  mapType);
    }

    /* 超速详情导出 */
    @ApiOperation(value = "超速详情导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/getOverSpeedDetailExport", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void getOverSpeedDetailExport(String token, Long carId, @RequestParam String startTime, @RequestParam String endTime,
                                         @RequestParam(defaultValue = "1") Integer mapType, HttpServletResponse response) {
        openApiPositionService.getOverSpeedDetailExport(token, carId, startTime, endTime, mapType, response);
    }


    /* 运行统计导出*/
    @ApiOperation("运行统计导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆编号", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, dataType = "String"),
            @ApiImplicitParam(name = "intervalTime", value = "停留时长（单位：秒）", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "mileage", value = "里程（单位：公里）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "driveTime", value = "行驶时长（单位：分钟）", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/distanceStaExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void distanceStaExport(String token, Long carId, String startTime, String endTime, Long intervalTime,
                                  Integer mileage, Integer driveTime, HttpServletResponse response) {
        openApiPositionService.distanceStaExport(token, carId, startTime, endTime, intervalTime, mileage, driveTime, response);
    }
}
