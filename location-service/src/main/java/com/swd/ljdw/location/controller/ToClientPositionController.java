package com.swd.ljdw.location.controller;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.pojo.location.mileage.CarMileageStaMore;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.entity.dto.appToClient.ToClientUser;
import com.swd.ljdw.location.entity.dto.appToClient.req.*;
import com.swd.ljdw.location.entity.dto.appToClient.res.*;
import com.swd.ljdw.location.entity.dto.position.ToClientPositionHistoryDto;
import com.swd.ljdw.location.entity.po.ToClientPosition;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.service.ToClientPositionService;
import com.swd.ljdw.location.util.BeanUtil;
import com.swd.ljdw.location.util.StringUtil;
import com.swd.ljdw.location.util.ValidatorUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description C端APP-位置
 * @Author ZCone
 * @Since 2022/11/15 13:57
 */
@Api(tags = "C端APP-位置")
@RestController
@RequestMapping("/toClient/position")
public class ToClientPositionController extends AbstractController {
    @Autowired
    private PositionService positionService;
    @Autowired
    private ToClientPositionService toClientPositionService;

    @ApiOperation("获取总里程+当日里程")
    @PostMapping(value = "/getTotalMileage", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientCarPosVo> getTotalMileage(@RequestBody ToClientCarPosDto carPosDto) {
        ToClientUser toClientUser = getToClientUser();
        Long carId = getCarId(carPosDto.getCarId(), carPosDto.getImei());

        ToClientCarPosVo carPosVo = toClientPositionService.getTotalMileage(carId, toClientUser);
        return JsonResponseUtil.succ(carPosVo);
    }

    @ApiOperation("获取设备里程周报（本周每天的里程）")
    @PostMapping(value = "/getMileageDetailByWeek", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientPosWeeklyVo> getMileageDetailByWeek(@RequestBody ToClientCarPosDto carPosDto) {
        ToClientUser toClientUser = getToClientUser();
        Long carId = getCarId(carPosDto.getCarId(), carPosDto.getImei());

        /** 权限校验 */
        //todo 权限校验
//        authToClientUserOperaCar(toClientUser.getUserType(), toClientUser.getUserId(), UserConstant.ACCOUNT_CAR, carId);

        ToClientPosWeeklyVo posWeeklyVo = toClientPositionService.getMileageDetailByWeek(carId, toClientUser);
        return JsonResponseUtil.succ(posWeeklyVo);
    }

    @ApiOperation("车辆轨迹回放")
    @PostMapping(value = "/replayTrack", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ToClientPosition>> replayTrack(@RequestBody ToClientPositionHistoryDto toClientPositionHistoryDto) {
        ToClientUser userToken = getToClientUser();
        /* 校验 */
        Assert.notNull(toClientPositionHistoryDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(toClientPositionHistoryDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(toClientPositionHistoryDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        List<Integer> pointTypes = toClientPositionHistoryDto.getPointTypes();
        if (CollUtil.isNotEmpty(pointTypes)) {
            Assert.notNull(pointTypes, DetailedErrorType.PARAM_IS_NULL);
        }
        List<ToClientPosition> list=toClientPositionService.replayTrack(userToken,toClientPositionHistoryDto);
        return JsonResponseUtil.succ(list);
    }

    /**
     *行程统计
     */
    @ApiOperation("行程统计")
    @PostMapping(value = "/getDistanceSta", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ToClientDistanceStaVo>> distanceSta(@RequestBody ToClientDistanceStaDto toClientDistanceStaDto) {
        ToClientUser userToken = getToClientUser();
        Assert.notNull(toClientDistanceStaDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        PageVO<ToClientDistanceStaVo> pageVO = toClientPositionService.distanceSta(toClientDistanceStaDto);
        return JsonResponseUtil.succ(pageVO.getData(),(int)pageVO.getTotal());
    }


    /**
     *获取有轨迹的日期
     */
    @ApiOperation("获取有轨迹的日期")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "long", required = true),
            @ApiImplicitParam(name = "times", value = "日期数组", dataType = "String", required = true)})
    @GetMapping(value = "/getTimeWithTrack")
    public JsonResult<ToClientPositionDay> getTimeWithTrack(Long carId, String times){
        TokenUser toClientUser = getTokenUser();
        List<String> days = positionService.existsByTime(carId, times, BeanUtil.copyToEntity(toClientUser, TokenUser.class));
        ToClientPositionDay toClientPositionDay=new ToClientPositionDay();
        toClientPositionDay.setDays(days);
        return JsonResponseUtil.succ(toClientPositionDay);
    }

    @ApiOperation("数据总览")
//    @RequiresPermissions("device:report:run:overview")
    @PostMapping(value = "/getStaOverviewData", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientPosStaVo> getStaOverviewData(@RequestBody ToClientPosStaDto posStaDto) {
        ToClientUser user = getToClientUser();
        String lang = user.getLang();
        Assert.hasLength(posStaDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(posStaDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        ToClientPosStaVo posStaVo = toClientPositionService.getStaOverviewData(posStaDto, user, getTokenUser());
        return JsonResponseUtil.succ(posStaVo);
    }

    @ApiOperation("里程统计数据总览")
    @PostMapping(value = "/getMileageSta", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientMileageStaVo> getMileageSta(@RequestBody ToClientMileageStaDto mileageStaDto) {
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        Long carId = mileageStaDto.getCarId();
        String imei = mileageStaDto.getImei();
        String startTime = mileageStaDto.getStartTime();
        String endTime = mileageStaDto.getEndTime();
        /**校验*/
        Assert.hasLength(mileageStaDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(mileageStaDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        //时间格式校验
        DateTimeUtil.StringToDateTime(startTime);
        DateTimeUtil.StringToDateTime(endTime);
        Long validCarId = getCarId(carId, imei);
        mileageStaDto.setCarId(validCarId);
        mileageStaDto.setUser(user);
        ToClientMileageStaVo mileageStaVo = toClientPositionService.getMileageSta(mileageStaDto);
        return JsonResponseUtil.succ(mileageStaVo);
    }

    @ApiOperation("里程统计详单")
    @PostMapping(value = "/getMileageDetail", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ToClientMileageDetailVo>> getMileageDetail(@RequestBody ToClientMileageStaDto mileageStaDto) {
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        Long carId = mileageStaDto.getCarId();
        String imei = mileageStaDto.getImei();
        String startTime = mileageStaDto.getStartTime();
        String endTime = mileageStaDto.getEndTime();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        //时间格式校验
        DateTimeUtil.StringToDateTime(startTime);
        DateTimeUtil.StringToDateTime(endTime);
        Long validCarId = getCarId(carId, imei);
        mileageStaDto.setCarId(validCarId);
        List<ToClientMileageDetailVo> mileageDetailVos = toClientPositionService.getMileageDetail(mileageStaDto, user);
        return JsonResponseUtil.succ(mileageDetailVos);
    }

    @ApiOperation("超速统计详单")
//    @RequiresPermissions("device:report:run:overSpeed")
    @PostMapping(value = "/getOverSpeedDetail", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientOverSpeedDetailVo> getOverSpeedDetail(@RequestBody ToClientOverSpeedDetailDto overSpeedDetailDto) {
        ToClientUser user = getToClientUser();
        Long carId = overSpeedDetailDto.getCarId();
        String startTime = overSpeedDetailDto.getStartTime();
        String endTime = overSpeedDetailDto.getEndTime();
        Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        // 判断是否是单车用户
        if (UserConstant.ACCOUNT_CAR.equals(user.getUserType())) {
            overSpeedDetailDto.setCarId(user.getUserId());
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        /**权限判断*/
        //todo token
//        authToClientUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        ToClientOverSpeedDetailVo overSpeedDetailVo = toClientPositionService.getOverSpeedDetail(overSpeedDetailDto);
        return JsonResponseUtil.succ(overSpeedDetailVo);
    }

    @ApiOperation("停留统计详单")
//    @RequiresPermissions("device:report:run:stopDetail")
    @PostMapping("/getStopDetail")
    public JsonResult<ToClientStopDetailVo> getStopDetail(@RequestBody ToClientStopDetailDto stopDetailDto) {
        ToClientUser userToken = getToClientUser();
        String startTime = stopDetailDto.getStartTime();
        String endTime = stopDetailDto.getEndTime();
        /* 校验 */
        Assert.hasLength(stopDetailDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        stopDetailDto.setMapType(stopDetailDto.getMapType() == null ? MapConstant.MAP_BAIDU : stopDetailDto.getMapType());
        stopDetailDto.setRowCount(stopDetailDto.getRowCount() == null ? 20 : stopDetailDto.getRowCount());
        stopDetailDto.setPageNO(stopDetailDto.getPageNO() == null ? 1 : stopDetailDto.getPageNO());
        /** 判断是否单车用户 */
        if (UserConstant.ACCOUNT_CAR.equals(userToken.getUserType())) {
            stopDetailDto.setCarId(userToken.getUserId());
        } else {
            Assert.notNull(stopDetailDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        }
        /**权限判断*/
        //todo token
//        authToClientUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_CAR, stopDetailDto.getCarId());
        ToClientStopDetailVo stopDetailVo = toClientPositionService.getStopDetail(stopDetailDto);
        return JsonResponseUtil.succ(stopDetailVo);
    }


    @ApiOperation("获取驾驶里程、平均时速、驾驶时长、驾驶次数数据")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "long", required = true),
            @ApiImplicitParam(name = "timeSpans", value = "timeSpans集合对象", dataType = "String", required = true),
            @ApiImplicitParam(name = "intervalTime", value = "间隔时间", dataType = "Long")})
    @GetMapping(value = "/getDistanceDetail")
    public JsonResult<List<ToClientCarMileageStaMoreVo>> statisticDriveSapn(Long carId, String timeSpans, Long intervalTime) {
        ToClientUser userToken = getToClientUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        /**权限判断*/
        //todo token
//        authToClientUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        if (StringUtil.isBlank(timeSpans)) {
            return JsonResponseUtil.succ();
        }
        List<CarMileageStaMore> staMoreList = JSON.parseArray(timeSpans, CarMileageStaMore.class);
        positionService.statisticDriveSapn(carId, staMoreList, intervalTime);
        List<ToClientCarMileageStaMoreVo> list = BeanUtil.copyToList(staMoreList,ToClientCarMileageStaMoreVo.class);
        return JsonResponseUtil.succ(list);
    }
}
