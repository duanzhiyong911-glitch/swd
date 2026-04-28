package com.swd.ljdw.location.controller.fleet;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaReqDto;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.controller.AbstractController;
import com.swd.ljdw.location.entity.fleet.*;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.service.fleet.IFleetPositionService;
import com.swd.ljdw.location.service.fleet.impl.CarSpeedMileageArchiveJobHandler;
import com.swd.ljdw.location.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * 位置
 *
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "定位")
@RestController
@RequestMapping("fleet/position")
@Slf4j
public class FleetPositionController extends AbstractController {

    @Autowired
    private IFleetPositionService fleetPositionService;
    @Autowired
    private CarSpeedMileageArchiveJobHandler carSpeedMileageArchiveJobHandler;
    @Autowired
    private PositionService positionService;
    @Qualifier("defaultThreadPool")
    @Resource
    private ThreadPoolTaskExecutor defaultthreadPoolTaskExecutor;
    @Qualifier("locationThreadPool")
    @Resource
    private ThreadPoolTaskExecutor locationthreadPoolTaskExecutor;
    @Autowired
    private CarService carService;

    @ApiOperation(value = "获取历史轨迹接口(单车)")
    @RequestMapping(value = "/queryHistory", method = {RequestMethod.POST})
//    @FunctionVersionCheck()
    @FunctionVersionCheck(urlMatch = true, functionId = 1011L,columnKey = "carId" , columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<FleetTrackSharingResp>> queryHistory(@RequestBody FleetTrackSharingReq req) {
        TokenUser user = getTokenUser();
        /* 校验 */
        Assert.notNull(req.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(fleetPositionService.queryHistory(req, user));
    }

    @ApiOperation(value = "实时监控-里程分析")
    @RequestMapping(value = "/analysisCarInfo", method = {RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1026L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<FleetMileageAnalysisResp> analysisCarInfo(@RequestBody FleetMileageAnalysisReq fleetMileageAnalyseDTO) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(fleetPositionService.analysisCarInfo(fleetMileageAnalyseDTO, tokenUser));
    }

    @ApiOperation(value = "轨迹下载(单车)接口")
    @RequestMapping(value = "/downLoadPosition", method = {RequestMethod.GET})
    @FunctionVersionCheck(functionId = 1014L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public void downLoadPosition(FleetTrackSharingReq req,
                                 @RequestHeader(value = "Accept-Language", defaultValue = "en") String lang,
                                 HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        user.setLang(StringUtil.isNotBlank(lang)?lang:user.getLang());
        Assert.notNull(req.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        fleetPositionService.downLoadPosition(user, req, response);
    }

    @ApiOperation(value = "状态统计")
    @RequestMapping(value = "/reportStatistics", method = {RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1026L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<List<FleetCarStatementResp>> stateStatistics(@RequestBody FleetCarStatementReq req) {
        TokenUser user = getTokenUser();
        Assert.notNull(req.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(req.getTypes(), DetailedErrorType.PARAM_IS_NULL);
        if (Objects.isNull(req.getMapType())) {
            req.setMapType(MapConstant.MAP_BAIDU);
        }
        return fleetPositionService.stateStatistics(req, user);
    }

    @ApiOperation(value = "状态统计下载")
    @RequestMapping(value = "/statusStatisticsDownload", method = {RequestMethod.GET})
    @FunctionVersionCheck(functionId = 1026L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public void statusStatisticsDownload(FleetCarStatementDownloadReq req,
                                         @RequestHeader(value = "Accept-Language", defaultValue = "en") String lang,
                                         HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.notNull(req.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        if (Objects.isNull(req.getMapType())) {
            req.setMapType(MapConstant.MAP_BAIDU);
        }
        fleetPositionService.statusStatisticsDownload(req, user, response, lang);
    }

    @ApiOperation(value = "历史定位（单车）")
    @RequestMapping(value = "/queryHistoryPosition", method = {RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1026L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<FleetHistoryPositionResp> queryHistoryPosition(@RequestBody FleetHistoryPositionReq req) {
        req.setMapType(Objects.isNull(req.getMapType())?MapConstant.MAP_BAIDU:req.getMapType());
        Assert.notNull(req.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(req.getRequestTime(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(fleetPositionService.queryHistoryPosition(req));
    }

    @ApiOperation(value = "速度与里程分析")
    @RequestMapping(value = "/speedAndMileagesStatistics", method = {RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1026L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<List<FleetSpeedAndMileageStatisticResp>> speedAndMileagesStatistics(@RequestBody FleetSpeedAndMileageStatisticReq req) {
        Assert.notNull(req.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(fleetPositionService.speedAndMileagesStatistics(req, getTokenUser()));
    }

    @ApiOperation(value = "行驶统计")
    @RequestMapping(value = "/drivingStatisticsList", method = {RequestMethod.POST})
    public JsonResult<List<FleetDrivingStatisticsResp>> drivingStatisticsList(@RequestBody FleetDrivingStatisticsReq req) {
        TokenUser user = getTokenUser();
        Assert.isNotBank(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        Page<FleetDrivingStatisticsResp> pageRes = fleetPositionService.drivingStatisticsList(req, user);
        return JsonResponseUtil.succ(pageRes.getRecords(), (int) pageRes.getTotal(), req.getPageIndex(), req.getPageSize());
    }

    @ApiOperation(value = "行驶统计下载")
    @RequestMapping(value = "/drivingStatisticsListDownload", method = {RequestMethod.GET})
    public void drivingStatisticsListDownload(FleetDrivingStatisticsExportReq req, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.isNotBank(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(req.getExportType(), DetailedErrorType.PARAM_IS_NULL);
        fleetPositionService.drivingStatisticsListDownload(req, user, response);
    }

    @ApiOperation(value = "里程统计")
    @RequestMapping(value = "/mileageStatistics", method = {RequestMethod.POST})
    public JsonResult<List<FleetMileageStatisticsResp>> mileageStatistics(@RequestBody FleetMileageStatisticsReq req) {
        TokenUser user = getTokenUser();
        Assert.isNotBank(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validTimeSpan(req.getStartTime(), req.getEndTime(), Boolean.TRUE, 31);
        return JsonResponseUtil.succ(fleetPositionService.mileageStatistics(req, user));
    }

    @ApiOperation(value = "里程统计下载")
    @RequestMapping(value = "/mileageStatisticsDownload", method = {RequestMethod.GET})
    public void mileageStatisticsDownload(FleetMileageStatisticsReq req, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.isNotBank(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validTimeSpan(req.getStartTime(), req.getEndTime(), Boolean.TRUE, 31);
        fleetPositionService.mileageStatisticsDownload(req, response, user);
    }

    @GetMapping("manualHandleCarSpeedMileageArchive")
    public void manualHandleCarSpeedMileageArchive(String yesterday) {
        carSpeedMileageArchiveJobHandler.handleCarSpeedMileageArchive(yesterday);
        log.info("手动执行-印度车队1.0-速度与里程-统计任务执行成功！统计时间：{}", yesterday);
    }

    @ApiOperation(value = "行程统计", notes = "根据查询条件统计车辆行驶里程")
    @ApiImplicitParam(name = "DistanceStaReqDto", value = "DistanceStaReqDto", required = true, dataTypeClass = DistanceStaReqDto.class)
    @RequestMapping(value = "/distanceSta", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1030L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<DistanceStaResDto>> distanceSta(@GetSassTokenUser(required = true, calssType = TokenUser.class) TokenUser tokenUser,
                                                           @RequestBody DistanceStaReqDto distanceStaReqDto) {

        PageVO<DistanceStaResDto> pageVO = positionService.distanceSta(distanceStaReqDto, 365);
        JsonResult<List<DistanceStaResDto>> jsonResult = JsonResponseUtil.succ();
        jsonResult.setTotal((int) pageVO.getTotal());
        jsonResult.setData(pageVO.getData());
        return jsonResult;
    }

}