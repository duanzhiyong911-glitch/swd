package com.swd.ljdw.location.controller;

import com.swd.ljdw.api.feign.location.RemotePositionTotalArchiveLogService;
import com.swd.ljdw.api.pojo.location.position.PositionTotalArchiveLogDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.convertor.PositionTotalArchiveLogConvertor;
import com.swd.ljdw.location.entity.po.PositionTotalArchiveLog;
import com.swd.ljdw.location.service.PositionTotalArchiveLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Api(tags = "归档数据-总数日志")
@RestController
@RequestMapping("/positionTotalArchiveLog")
public class PositionTotalArchiveLogController implements RemotePositionTotalArchiveLogService {

    @Autowired
    private PositionTotalArchiveLogService positionTotalArchiveLogService;


    @ApiOperation(value = "获取总里程编辑记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imei", value = "设备IMEI号"),
            @ApiImplicitParam(name = "pageIndex", value = "当前页码，默认值为1"),
            @ApiImplicitParam(name = "pageSize", value = "每页显示的记录数，默认值为20")
    })
    @GetMapping("/getList")
    public JsonResult<List<PositionTotalArchiveLogDto>> getList(@RequestParam String imei,
                                             @RequestParam(defaultValue = "1") Integer pageIndex,
                                             @RequestParam(defaultValue = "20") Integer pageSize) {
        Integer count = positionTotalArchiveLogService.getCount(imei);
        List<PositionTotalArchiveLog> list = new ArrayList<>();
        if (count > 0) {
            list = positionTotalArchiveLogService.getList(imei, pageIndex, pageSize);
        }
        List<PositionTotalArchiveLogDto> positionTotalArchiveLogDtos = PositionTotalArchiveLogConvertor.INSTANCE.toDtoList(list);
        JsonResult result = JsonResponseUtil.succ(positionTotalArchiveLogDtos);
        result.setTotal(count);
        result.setPageIndex(pageIndex);
        result.setPageSize(pageSize);
        return result;
    }

    @ApiOperation(value = "获取总里程编辑记录数量")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imei", value = "设备IMEI号"),
    })
    @GetMapping("/getCount")
    public JsonResult<Integer> getCount(@RequestParam String imei) {
        Integer count = positionTotalArchiveLogService.getCount(imei);
        return JsonResponseUtil.succ(count);
    }

    @PostMapping("/insert")
    public JsonResult<Integer> insert(@RequestBody PositionTotalArchiveLogDto logDto) {
        PositionTotalArchiveLog positionTotalArchiveLog = PositionTotalArchiveLogConvertor.INSTANCE.dtoToPO(logDto);
        positionTotalArchiveLogService.insert(positionTotalArchiveLog);
        return JsonResponseUtil.succ(1);
    }
}
