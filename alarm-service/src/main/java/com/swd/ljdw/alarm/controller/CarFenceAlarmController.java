package com.swd.ljdw.alarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.convertor.CarFenceAlarmConvertor;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceAlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceAlarmStatisticDto;
import com.swd.ljdw.alarm.entity.dto.req.CarInOutFenceDetailDto;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceAlarmVo;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceStatisticVo;
import com.swd.ljdw.alarm.entity.dto.res.CarInOutFenceAlarmVo;
import com.swd.ljdw.alarm.entity.po.CarFenceAlarm;
import com.swd.ljdw.alarm.entity.po.CarInOutFenceAlarm;
import com.swd.ljdw.alarm.service.CarFenceAlarmService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.feign.alarm.RemoteCarFenceAlarmService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceAlarmDetailDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceAlarmVo;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@Api(tags = "电子围栏报警")
@RestController
@RequestMapping(RemoteCarFenceAlarmService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class CarFenceAlarmController extends AbstractController implements RemoteCarFenceAlarmService {


    @Autowired
    private CarFenceAlarmService carFenceAlarmService;

    /**
     * 出入围栏统计
     * */
    @ApiOperation(value = "出入围栏统计")
    @ApiImplicitParam(name = "CarFenceAlarmStatisticDto", value = "电子围栏报警统计DTO。")
    @PostMapping("/statistic")
    public JsonResult statistic(@RequestBody CarFenceAlarmStatisticDto carFenceAlarmStatisticDto){
        IPage<CarFenceStatisticVo> statisticPage = carFenceAlarmService.statistic(carFenceAlarmStatisticDto, getTokenUser());
        return JsonResponseUtil.succ(statisticPage.getRecords(), Math.toIntExact(statisticPage.getTotal()));
    }

    /**
     * 出入围栏统计
     * */
    @ApiOperation(value = "出入围栏统计导出")
    @ApiImplicitParam(name = "carFenceAlarmStatisticDto", value = "电子围栏报警统计DTO")
    @PostMapping("/statisticExport")
    @CommonRepeatRequestChecker
    public void statisticExport(@RequestBody CarFenceAlarmStatisticDto carFenceAlarmStatisticDto, HttpServletResponse response){
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        carFenceAlarmService.statisticExport(carFenceAlarmStatisticDto, user, response);
    }

    /**
     * 出入围栏详单
     * */
    @ApiOperation(value = "出入围栏详单")
    @ApiImplicitParam(name = "CarInOutFenceDetailDto", value = "出入围栏详单dto")
    @PostMapping("/inOutFenceDetail")
    public JsonResult inOutFenceDetail(@RequestBody CarInOutFenceDetailDto carInOutFenceDetailDto){
        IPage<CarInOutFenceAlarmVo> page = carFenceAlarmService.inOutFenceDetail(carInOutFenceDetailDto, getTokenUser());
        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
    }

    /**
     * 出入围栏详单导出
     * */
    @ApiOperation(value = "出入围栏详单导出")
    @ApiImplicitParam(name = "carInOutFenceDetailDto", value = "出入围栏详单详情dto")
    @PostMapping("/inOutFenceDetailExport")
    @CommonRepeatRequestChecker
    public void inOutFenceDetailExport(@RequestBody CarInOutFenceDetailDto carInOutFenceDetailDto, HttpServletResponse response){
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        carFenceAlarmService.inOutFenceDetailExport(carInOutFenceDetailDto, user, response);
    }

    /**
     * 围栏报警详单
     * */
    @ApiOperation(value = "围栏报警详单")
    @ApiImplicitParam(name = "CarFenceAlarmDetailDto", value = "电子围栏报警详情dto")
    @PostMapping("/fenceAlarmDetail")
    public JsonResult<List<CarFenceAlarmVo>> fenceAlarmDetail(@RequestBody CarFenceAlarmDetailDto reqDto){
        IPage<CarFenceAlarmVo> page = carFenceAlarmService.fenceDetail(reqDto, getTokenUser());
        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()), reqDto.getPageIndex(), reqDto.getPageSize());
    }

    /**
     * 围栏报警详单导出
     * */
    @ApiOperation(value = "围栏报警详单导出")
    @ApiImplicitParam(name = "carFenceAlarmDetailDto", value = "电子围栏报警详情dto")
    @PostMapping("/fenceAlarmDetailExport")
    @CommonRepeatRequestChecker
    public void fenceAlarmDetailExport(@RequestBody CarFenceAlarmDetailDto carFenceAlarmDetailDto, HttpServletResponse response){
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        carFenceAlarmService.fenceAlarmDetailExport(carFenceAlarmDetailDto, user, response);
    }

    @Override
    @PostMapping("/findCarFenceIdByPage")
    public JsonResult<List<Long>> findCarFenceIdByPage(@RequestBody RemoteCarFenceIdDto dto) {
        List<Long> list = carFenceAlarmService.findCarFenceIdByPage(dto);
        return JsonResponseUtil.succ(list);
    }

    @Override
    @PostMapping("/findFenceAlarmsByPage")
    public JsonResult<List<RemoteCarFenceAlarm>> findFenceAlarmsByPage(@RequestBody RemoteFenceAlarmDetailDto dto) {
        List<CarFenceAlarm> list = carFenceAlarmService.findFenceAlarmsByPage(dto);
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteCarFenceAlarm.class));
    }

    @Override
    @PostMapping("/findInOutFenceByPage")
    public JsonResult<List<RemoteCarInOutFenceAlarm>> findInOutFenceByPage(@RequestBody InOutFenceAlarmListDto dto) {
        List<CarInOutFenceAlarm> list = carFenceAlarmService.findInOutFenceByPage(dto);
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteCarInOutFenceAlarm.class));
    }

    @Override
    @PostMapping("/findInOutFenceByPageAndImeiList")
    public JsonResult<List<RemoteCarInOutFenceAlarm>> findInOutFenceByPageAndImeiList(@RequestBody InOutFenceAlarmListDto dto) {
        List<CarInOutFenceAlarm> list = carFenceAlarmService.findInOutFenceByPageAndImeiList(dto);
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteCarInOutFenceAlarm.class));
    }

    @Override
    @PostMapping("/findInterval")
    public JsonResult<List<RemoteCarInOutFenceAlarm>> findInterval(@RequestBody InOutFenceIntervalDto dto) {
        List<CarInOutFenceAlarm> list = carFenceAlarmService.findInterval(dto);
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteCarInOutFenceAlarm.class));
    }

    @Override
    public JsonResult<List<RemoteCarFenceAlarmVo>> fenceAlarmDetailForApi(RemoteCarFenceAlarmDetailDto carFenceAlarmDetailDto) {
        IPage<CarFenceAlarmVo> page = carFenceAlarmService.fenceDetail(CarFenceAlarmConvertor.INSTANCE.carFenceAlarmDetailDtoFromRemoteCarFenceAlarmDetailDto(carFenceAlarmDetailDto), UserContextHolder.getCurrentUser().get());
        return JsonResponseUtil.succ(CarFenceAlarmConvertor.INSTANCE.carFenceAlarmVoListToRemoteCarFenceAlarmVoList(page.getRecords()), Math.toIntExact(page.getTotal()), carFenceAlarmDetailDto.getPageIndex(), carFenceAlarmDetailDto.getPageSize());
    }


    @ApiOperation ("围栏超速报警详单数据补偿接口,不涉及到前端调用")
    @GetMapping ("/carFenceAlarmDataCompensation")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "组织id", required = false, paramType = "query"),
            @ApiImplicitParam(name = "fenceType", value = "围栏类型", required = false, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间 utc时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间 utc时间", required = false, paramType = "query")
    })
    public JsonResult<Boolean> carFenceAlarmDataCompensation (@RequestParam ("entId") Long entId,
            @RequestParam ("fenceType") Integer fenceType, @RequestParam ("startTime") String startTime, @RequestParam ("endTime") String endTime) {
        carFenceAlarmService.carFenceAlarmDataCompensation(entId,fenceType, startTime, endTime);
        return JsonResponseUtil.succ();
    }


}
