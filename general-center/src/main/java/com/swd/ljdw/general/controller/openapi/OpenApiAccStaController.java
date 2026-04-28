package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.pojo.device.AccGroupByCarSta;
import com.swd.ljdw.api.pojo.device.AccHistoryDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.service.openapi.OpenApiAccStaService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@Slf4j
@Api(value = "开放api acc统计接口")
@RequestMapping("openapi/accSta")
public class OpenApiAccStaController {

    @Autowired
    private OpenApiAccStaService openApiAccStaService;

    /* 按车辆统计导出 */
    @ApiOperation(value = "分组查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "rowCount", value = "行数"),
            @ApiImplicitParam(name = "pageNO", value = "页码")
    })
    @RequestMapping(value = "/queryGroupByCar", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<AccGroupByCarSta>> queryGroupByCar(String token, Long userId, String startTime, String endTime, Integer rowCount, Integer pageNO) {
        return openApiAccStaService.queryGroupByCar(token, userId, startTime, endTime, rowCount, pageNO);
    }


    /* 按车辆统计导出 */
    @ApiOperation(value = "按车辆统计导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间")
    })
    @RequestMapping(value = "/queryGroupByCarExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryGroupByCarExport(String token, Long userId, String startTime, String endTime, HttpServletResponse response) {
        openApiAccStaService.queryGroupByCarExport(token, userId, startTime, endTime, response);
    }

    @ApiOperation("查询详细")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆id", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "state", value = "Acc状态(1:打开；0:关闭;无：全部)", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", required = false, dataType = "String"),
            @ApiImplicitParam(name = "rowCount", value = "每页显示数量（默认20)", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageNO", value = "请求页数（默认第一页））", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/queryDetail", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<AccHistoryDto>> queryDetail(String token, Long carId, String startTime, String endTime, Integer state, Integer rowCount, Integer pageNO, Integer mapType) {
        return openApiAccStaService.queryDetail(token, carId, startTime, endTime, state, rowCount, pageNO, mapType);
    }

    @ApiOperation(value = "查询详细导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "state", value = "状态")
    })
    @RequestMapping(value = "/queryDetailExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryDetailExport(String token, Long carId, String startTime, String endTime, Integer state, HttpServletResponse response) {
        openApiAccStaService.queryDetailExport(token, carId, startTime, endTime, state, response);
    }


}
