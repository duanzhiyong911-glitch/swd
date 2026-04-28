package com.swd.ljdw.alarm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.req.*;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.service.EventCenterService;
import com.swd.ljdw.alarm.service.VideoMachineAlarmService;
import com.swd.ljdw.api.pojo.alarm.RemoteEventHandleStatDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteEventCenterToastConfigReq;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;

/**
 * @author LJY
 */
@RestController
@RequestMapping("/eventCenter")
@Api(tags = "事件中心")
@Slf4j
public class EventCenterController extends AbstractController {

    @Autowired
    private EventCenterService eventCenterService;

    @Autowired
    private VideoMachineAlarmService videoMachineAlarmService;

    @ApiOperation("获取事件处理统计数据")
    @PostMapping("/monitor/handleStat")
    public JsonResult<RemoteEventHandleStatDto> getHandleStat(@RequestBody @NotNull EventStatQueryDto queryDTO) {
        TokenUser user = getTokenUser();
        if (UserUtils.isSwdEnterprise(user.getEntId())) {
            queryDTO.setIncludeSub(false);
        }
        return JsonResponseUtil.succ(eventCenterService.getHandleStat(user, queryDTO));
    }

    @ApiOperation("获取当前月或30天内事件统计数据")
    @PostMapping("/monitor/AlarmStat")
    public JsonResult<AlarmStatVo> getAlarmStat(@RequestBody @NotNull EventStatQueryDto queryDTO) {
        TokenUser user = getTokenUser();
        if (UserUtils.isSwdEnterprise(user.getEntId())) {
            queryDTO.setIncludeSub(false);
        }
        return JsonResponseUtil.succ(eventCenterService.getAlarmStat(user, queryDTO));
    }

    @ApiOperation("获取未解决事件分页列表")
    @PostMapping("/monitor/unsolvedAlarmPageList")
    public JsonResult<UnsolvedAlarmListVo> getUnsolvedAlarmPageList(@RequestBody EventStatQueryDto queryDTO) {
        TokenUser user = getTokenUser();
        if (UserUtils.isSwdEnterprise(user.getEntId())) {
            queryDTO.setIncludeSub(false);
        }
        Page<UnsolvedAlarmVo> page = eventCenterService.getUnsolvedAlarmPageList(user, queryDTO);
        return JsonResponseUtil.succ(new UnsolvedAlarmListVo(page.getRecords()), (int) page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    @ApiOperation("事件中心设备数量、风险数量统计")
    @PostMapping("/stat")
    public JsonResult<EventCenterStatVo> stat(@RequestBody EventStatQueryDto queryDTO) {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(eventCenterService.stat(queryDTO.getIncludeSub(), user));
    }

    @ApiOperation("事件中心分页列表")
    @PostMapping("/pageList")
    public JsonResult<List<EventCenterListVo>> pageList(@RequestBody @NotNull EventCenterQueryReq req) {
        checkPageListQueryReq(false, req);
        TokenUser user = getTokenUser();
        if (UserUtils.isSwdEnterprise(user.getEntId())) {
            req.setIncludeSub(false);
        }
        return eventCenterService.pageListJsonResult(user, req, false);
    }

    @ApiOperation("事件中心分页列表-APP")
    @PostMapping("/app/pageList")
    public JsonResult<List<EventCenterListVo>> appPageList(@RequestBody @NotNull EventCenterQueryReq req) {
        checkPageListQueryReq(false, req);
        TokenUser user = getTokenUser();
        if (UserUtils.isSwdEnterprise(user.getEntId())) {
            req.setIncludeSub(false);
        }
        return eventCenterService.pageListJsonResult(user, req, true);
    }

    @ApiOperation("事件中心事件详情")
    @PostMapping("/detail")
    public JsonResult<EventCenterDetailVo> detail(@RequestBody @NotNull EventCenterQueryReq req) {
        checkDetailQueryReq(req);
        TokenUser user = getTokenUser();
        if (UserUtils.isSwdEnterprise(user.getEntId())) {
            req.setIncludeSub(false);
        }
        return JsonResponseUtil.succ(eventCenterService.detail(user, req));
    }

    @ApiOperation("事件处理")
    @PostMapping("/handle")
    public JsonResult<Void> handle(@RequestBody @NotNull EventCenterHandleReq req) {
        eventCenterService.handle(getTokenUser(), req);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("事件实时弹窗配置查询")
    @GetMapping("/queryToastConfig")
    public JsonResult<EventCenterToastConfigVo> queryToastConfig() {
        return JsonResponseUtil.succ(eventCenterService.queryToastConfig(getTokenUser()));
    }

    @ApiOperation("事件实时弹窗配置更新")
    @PostMapping("/updateToastConfig")
    public JsonResult<Void> updateToastConfig(@RequestBody @NotNull RemoteEventCenterToastConfigReq req) {
        eventCenterService.updateToastConfig(getTokenUser(), req);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("事件实时弹窗")
    @PostMapping("/alarmToast")
    public JsonResult<List<EventCenterListVo>> alarmToast(@RequestBody @NotNull EventCenterToastReq req) {
        /* 校验 */
        Assert.notNull(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(req.getIncludeSub(), DetailedErrorType.PARAM_IS_NULL);
        TokenUser user = getTokenUser();
        if (UserUtils.isSwdEnterprise(user.getEntId())) {
            req.setIncludeSub(false);
        }
        return JsonResponseUtil.succ(eventCenterService.queryAlarm(user, req));
    }

    @ApiOperation("事件中心分页列表导出")
    @PostMapping("/exportPageList")
    public void exportExcel(HttpServletResponse response,
                            @RequestHeader("Accept-Language") String lang,
                            @RequestBody @NotNull EventCenterQueryReq req) {
        checkPageListQueryReq(true, req);
        TokenUser user = getTokenUser();
        if (UserUtils.isSwdEnterprise(user.getEntId())) {
            req.setIncludeSub(false);
        }
        eventCenterService.exportPageList(response, lang, user, req);
    }

    @ApiOperation("事件中心事件详情导出")
    @PostMapping("/exportDetail")
    public JsonResult<Void> exportDetail(@RequestHeader("Accept-Language") String lang, @RequestBody @NotNull EventCenterQueryReq req) {
        checkExportDetailReq(req);
        TokenUser user = getTokenUser();
        if (UserUtils.isSwdEnterprise(user.getEntId())) {
            req.setIncludeSub(false);
        }
        eventCenterService.exportDetail(lang, user, req);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("事件中心事件详情导出分页查询")
    @PostMapping("/pageListExportTask")
    public JsonResult<List<AlarmDetailExportTaskVo>> pageListExportTask(@RequestBody @NotNull CommonBaseReq req) {
        checkPageListExportTaskParam(req);
        return eventCenterService.pageListExportTask(getTokenUser(), req);
    }

    @ApiOperation("事件中心事件详情导出记录删除")
    @PostMapping("/deleteExportDetailTask")
    public JsonResult<Void> deleteExportDetailTask(@RequestBody @NotNull AlarmDetailExportTaskDeleteReq req) {
        eventCenterService.deleteExportDetailTask(req.getId(), getTokenUser());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("事件中心事件类型")
    @GetMapping("/getAlarmType")
    public JsonResult<List<AlarmTypeVo>> getAlarmType(@RequestHeader("Accept-Language") String lang) {
        return JsonResponseUtil.succ(eventCenterService.getAlarmType(lang));
    }

    private void checkExportDetailReq(EventCenterQueryReq req) {
        if (StringUtils.isBlank(req.getAlarmId())
                || Objects.isNull(req.getCarId())
                || Objects.isNull(req.getMapType())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
    }

    private void checkDetailQueryReq(EventCenterQueryReq req) {
        if (StringUtils.isBlank(req.getAlarmId())
                || Objects.isNull(req.getCarId())
                || Objects.isNull(req.getMapType())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
    }

    private void checkPageListQueryReq(boolean isExport, EventCenterQueryReq req) {
        if (StringUtils.isBlank(req.getStartTime())
                || StringUtils.isBlank(req.getEndTime())
                || Objects.isNull(req.getMapType())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        if (!isExport) {
            if (Objects.isNull(req.getPageIndex()) || Objects.isNull(req.getPageSize())) {
                throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
            }
        }
    }

    private void checkPageListExportTaskParam(CommonBaseReq req) {
        if (Objects.isNull(req.getPageIndex()) || Objects.isNull(req.getPageSize())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
    }

    /**
     * 视频报警数据清洗
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return success
     */
    @GetMapping("videoMachineAlarmDataCleansing")
    public JsonResult<Void> videoMachineAlarmDataCleansing(@RequestParam("startTime") String startTime,
                                                 @RequestParam("endTime") String endTime){
        videoMachineAlarmService.videoMachineAlarmDataCleansing(startTime, endTime);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("报警弹窗数据清理")
    @PostMapping("/delByAlarmTime")
    public JsonResult<Void> delByAlarmTime() {
        eventCenterService.delByAlarmTime();
        return JsonResponseUtil.succ();
    }

}


