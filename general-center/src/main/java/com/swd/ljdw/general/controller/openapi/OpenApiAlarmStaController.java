package com.swd.ljdw.general.controller.openapi;

import com.alibaba.nacos.common.utils.Objects;
import com.swd.ljdw.api.feign.alarm.RemoteAlarmStaService;
import com.swd.ljdw.api.pojo.RemoteExportResDto;
import com.swd.ljdw.api.pojo.RemoteExportResListDto;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import com.swd.ljdw.api.pojo.alarm.RemoteCarPathPlanAlarmDTO;
import com.swd.ljdw.api.pojo.alarm.RemoteCarRouteAlarmVo;
import com.swd.ljdw.api.pojo.alarm.api.CarAlarmDTO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonOpenApiResult;
import com.swd.ljdw.api.pojo.RemoteExportResDto;
import com.swd.ljdw.api.pojo.RemoteExportResListDto;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.entity.openapi.dto.OpenApiCarAlarmDTO;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiAlarmGroupByCarVo;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiMachineAlarmVo;
import com.swd.ljdw.general.service.openapi.OpenApiAlarmStaService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Description OpenApiAlarmStaController
 * @Author wangyi
 * @Date 2025-02-14
 */
@RestController
@Slf4j
@Api (tags = "开放api报警详情接口", description = "开放api报警详情接口")
@RequestMapping("openapi/alarmSta")
public class OpenApiAlarmStaController extends AbstractController {
    @Autowired
    private OpenApiAlarmStaService openApiAlarmStaService;
    @Autowired
    private RemoteAlarmStaService remoteAlarmStaService;

    /* 查询详细 */
    @RequestMapping(value = "/queryDetail", method = {RequestMethod.GET, RequestMethod.POST})
    @Operation (
            summary = "报警详单",
            description = "根据条件查询车辆报警详细信息",
            parameters = {
                    @Parameter (
                            name = "carAlarmDTO",
                            description = "查询参数",
                            in = ParameterIn.QUERY,
                            content = @Content (schema = @Schema (implementation = OpenApiCarAlarmDTO.class))
                    )
            }
    )
    public JsonResult<List<OpenApiMachineAlarmVo>> queryDetail(OpenApiCarAlarmDTO carAlarmDTO) {
        log.info("OpenApiPositionController.queryDetail, request: {}", carAlarmDTO);
        return openApiAlarmStaService.queryDetail(carAlarmDTO);
    }

    /* 按车辆统计 */
    @ApiOperation("报警总览(按设备分组统计)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "目标代理商id(不填当前用户）", required = false, dataType = "Long",example = "1"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", required = false, dataType = "String",example = "2024-01-01 00:00:00"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", required = false, dataType = "String",example = "2024-01-01 00:00:00"),
            @ApiImplicitParam(name = "rowCount", value = "请求页数（默认第一页）", required = false, dataType = "Integer",example = "1"),
            @ApiImplicitParam(name = "pageNO", value = "每页显示数量（默认20）", required = false, dataType = "Integer",example = "20"),
            @ApiImplicitParam(name = "groupId", value = "组id 默认是 0", required = false, dataType = "Integer",example = "0")
    })
    @RequestMapping(value = "/queryGroupByCar", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<OpenApiAlarmGroupByCarVo>> queryGroupByCar(String token, Long userId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer groupId) {
        log.info("OpenApiAlarmStaController.queryGroupByCar, request: {}, {}, {}, {}, {}, {}, {}", token, userId, startTime, endTime, rowCount, pageNO, groupId);
        TokenUser user = getTokenUser();
        return openApiAlarmStaService.queryGroupByCar(token, userId, startTime, endTime, rowCount, pageNO, groupId, user);
    }


    @ApiOperation(value = "路线详情")
    @ApiImplicitParam(name = "carPathPlanAlarmDTO", value = "车辆路径规划告警DTO", required = true, dataTypeClass = RemoteCarPathPlanAlarmDTO.class)
    @RequestMapping(value = "/routeDetail", method = {RequestMethod.POST})
    public JsonResult<List<RemoteCarRouteAlarmVo>> routeDetail(@RequestBody RemoteCarPathPlanAlarmDTO carPathPlanAlarmDTO) {
        return remoteAlarmStaService.routeDetailApi(carPathPlanAlarmDTO);
    }


    @ApiOperation(value = "按车辆统计导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户ID"),
            @ApiImplicitParam(name = "groupId", value = "分组ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间")
    })
    @RequestMapping(value = "/queryGroupByCarExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryGroupByCarExport(String token, Long userId, Long groupId, String startTime, String endTime, HttpServletResponse response,
                                      String alarmTypes) {
        JsonResult<RemoteExportResDto> result = remoteAlarmStaService.queryGroupByCarExportFeign(userId, groupId, startTime, endTime, alarmTypes);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())){
            return;
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getResult());
    }

    /* 按天统计 */
    @ApiOperation("按天统计")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆id", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", required = false, dataType = "String"),
            @ApiImplicitParam(name = "alarmType", value = "报警类型", required = false, dataType = "String"),
            @ApiImplicitParam(name = "rowCount", value = "每页显示数量（默认20）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageNO", value = "请求页数（默认第一页）", required = false, dataType = "Integer")
    })

    @RequestMapping(value = "/queryGroupByDay", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<AlarmGroupByDayVo>> queryGroupByDay(String token, Long carId, String startTime, String endTime, Integer alarmType, Integer rowCount, Integer pageNO) {
        return remoteAlarmStaService.queryGroupByDayFeign(carId, startTime, endTime, pageNO, rowCount);
    }

    @ApiOperation(value = "按天统计 导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "alarmType", value = "告警类型")
    })
    @RequestMapping(value = "/queryGroupByDayExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryGroupByDayExport(String token, Long carId, String startTime, String endTime, String alarmTypes,
                                      HttpServletResponse response) {
        JsonResult<RemoteExportResDto> result = remoteAlarmStaService.queryGroupByDayExportFeign(carId, startTime, endTime, alarmTypes);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())){
            return;
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getResult());
    }

    /* 查询详细导出 */
    @ApiOperation(value = "查询详细导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "alarmTypes", value = "告警类型")
    })
    @RequestMapping(value = "/queryDetailExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryDetailExport(String token, Long carId, String startTime, String endTime, String alarmTypes,
                                  HttpServletResponse response) {
        JsonResult<RemoteExportResListDto> result = remoteAlarmStaService.queryDetailExportFeign(carId, startTime, endTime, alarmTypes);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())){
            return;
        }
        ExportExcelUtils.exportExcelByList(response,result.getData().getTableHeads(), DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getResult());
    }
}
