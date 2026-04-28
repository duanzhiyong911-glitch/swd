package com.swd.ljdw.location.controller;

import com.swd.ljdw.api.pojo.location.mileage.TodayMileageVo;
import com.swd.ljdw.api.pojo.location.phone.*;
import com.swd.ljdw.api.pojo.location.position.TrackParamDto;
import com.swd.ljdw.api.pojo.location.position.TrackPoint;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.entity.dto.position.ToClientPositionHistoryDto;
import com.swd.ljdw.location.entity.po.ToClientPosition;
import com.swd.ljdw.location.service.PhonePositionHandlerService;
import com.swd.ljdw.location.service.ToClientPositionService;
import com.swd.ljdw.location.util.BeanUtil;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * The type Remote phone statistics service.
 * @author icxx
 */
@RestController
@RequestMapping("/phone/statistics")
public class PhoneStatisticsController  {

    @Autowired
    private PhonePositionHandlerService phonePositionHandlerService;

    @Autowired
    private ToClientPositionService toClientPositionService;

    @ApiOperation("手机设备-行程记录（1.4.0）")
    @PostMapping("/routeSta")
    public JsonResult<PhoneRouteStaVO> routeSta(@RequestBody PhoneStaDTO params) {
        PhoneRouteStaVO phoneRouteStaVO = phonePositionHandlerService.routeSta(params);
        return JsonResponseUtil.succ(phoneRouteStaVO);
    }

    @ApiOperation("手机设备-停留统计（1.4.0）")
    @PostMapping("/stopSta")
    public JsonResult<PhoneStopStaVO> stopSta(@RequestBody PhoneStaDTO params) {
        PhoneStopStaVO phoneStopStaVO = phonePositionHandlerService.stopSta(params);
        return JsonResponseUtil.succ(phoneStopStaVO);
    }

    @ApiOperation("手机设备-移动统计（1.4.0）")
    @PostMapping("/moveSta")
    public JsonResult<PhoneMoveStaVO> moveSta(@RequestBody PhoneStaDTO params) {
        PhoneMoveStaVO phoneMoveStaVO = phonePositionHandlerService.moveSta(params);
        return JsonResponseUtil.succ(phoneMoveStaVO);
    }

    @ApiOperation("手机设备-数据总览（1.4.0）")
    @PostMapping("/dataOverview")
    public JsonResult<PhoneDataOverviewVO> dataOverview(@RequestBody PhoneStaDTO params) {
        PhoneDataOverviewVO phoneDataOverviewVO = phonePositionHandlerService.dataOverview(params);
        return JsonResponseUtil.succ(phoneDataOverviewVO);
    }

    @ApiOperation("手机设备-轨迹回放（1.4.0）")
    @PostMapping("/replayTrack")
    public JsonResult<List<TrackPoint>> replayTrack(@RequestBody TrackParamDto params) {
        Integer sceneType = params.getSceneType();
        if (1 == sceneType) {
            return JsonResponseUtil.succ(phonePositionHandlerService.replayTrack(params));
        } else {
            List<TrackPoint> resultList = new ArrayList<>();
            ToClientPositionHistoryDto toClientPositionHistoryDto = BeanUtil.copyToEntity(params, ToClientPositionHistoryDto.class);
            toClientPositionHistoryDto.setCarId(params.getDeviceId());
            List<ToClientPosition> list = toClientPositionService.getReplayTrack(toClientPositionHistoryDto);
            for (ToClientPosition toClientPosition : list) {
                TrackPoint trackPoint = BeanUtil.copyToEntity(toClientPosition, TrackPoint.class);
                resultList.add(trackPoint);
            }
            return JsonResponseUtil.succ(resultList);
        }
    }

}
