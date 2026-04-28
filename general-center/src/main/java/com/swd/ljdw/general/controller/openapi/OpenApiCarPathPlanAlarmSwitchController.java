package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.alarm.RemoteCarPathPlanAlarmSwitchService;
import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchAddOrUpdateDto;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.controller.AbstractController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author LSY
 * @since 2025/2/20
 */
@RestController
@Slf4j
@Api(value = "开放api路线告警开关接口")
@RequestMapping("openapi/carPathPlanAlarmSwitch")
public class OpenApiCarPathPlanAlarmSwitchController extends AbstractController {

    @Autowired
    private RemoteCarPathPlanAlarmSwitchService remoteCarPathPlanAlarmSwitchService;

    /**
     * 单路线告警查询
     * */
    @ApiOperation(value = "单路线告警查询")
    @ApiImplicitParam(name = "id", value = "id")
    @GetMapping("/query")
    public JsonResult<CarPathPlanAlarmVo> query(Long id){
        Assert.notNull(id, DetailedErrorType.PARAM_IS_NULL);
        return remoteCarPathPlanAlarmSwitchService.queryApi(id);
    }

    /**
     * 新增路线告警
     * */
    @ApiOperation(value = "新增路线告警")
    @ApiImplicitParam(name = "dto", value = "车辆路径规划报警开关添加或更新参数")
    @PostMapping("/add")
    public JsonResult<Void> add(@RequestBody CarPathPlanAlarmSwitchAddOrUpdateDto dto){
        return remoteCarPathPlanAlarmSwitchService.add(dto);
    }

    /**
     * 列表查询路线告警
     * */
    @ApiOperation(value = "列表查询路线告警")
    @ApiImplicitParam(name = "dto", value = "路线告警查询DTO")
    @PostMapping("/list/query")
    public JsonResult<List<CarPathPlanAlarmVo>> queryList(@RequestBody CarPathPlanAlarmSwitchQueryDto dto){
        return remoteCarPathPlanAlarmSwitchService.queryList(dto);
    }

    /**
     * 更新路线告警
     * */
    @ApiOperation(value = "更新路线告警")
    @ApiParam(name = "dto", value = "车辆路径规划报警开关添加或更新参数")
    @PutMapping("/update")
    public JsonResult<Void> update(@RequestBody CarPathPlanAlarmSwitchAddOrUpdateDto dto){
        return remoteCarPathPlanAlarmSwitchService.update(dto);
    }

    /**
     * 删除路线告警
     * */
    @ApiOperation(value = "删除路线告警")
    @ApiImplicitParam(name = "id", value = "id")
    @DeleteMapping("/delete")
    public JsonResult<Void> delete(Long id){
        return remoteCarPathPlanAlarmSwitchService.delete(id);
    }

    /**
     * 删除路线告警
     * */
    @ApiOperation(value = "批量删除路线告警")
    @ApiImplicitParam(name = "ids", value = "多个id")
    @DeleteMapping("/deleteBatch")
    public JsonResult<Void> deleteBatch(@RequestBody Long[] ids){
        return remoteCarPathPlanAlarmSwitchService.deleteBatch(ids);
    }
}
