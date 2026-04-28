package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitch;
import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitchVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.service.openapi.OpenApiUserCarAlarmSwitchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Slf4j
@Api(value = "开放api报警详情接口")
@RequestMapping("openapi/userCarAlarmSwitch")
public class OpenApiUserCarAlarmSwitchController {

    @Autowired
    private OpenApiUserCarAlarmSwitchService openApiUserCarAlarmSwitchService;

    /**
     * 查询用户告警开关
     * 新方法getAllByUserId
     */
    @ApiOperation(value = "查询用户告警开关", notes = "查询用户告警开关")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", paramType = "query")
    })
    @RequestMapping(value = "/getByUserId", method = {RequestMethod.POST, RequestMethod.GET})
    @Deprecated
    public JsonResult<List<UserCarAlarmSwitchVo>> getByUserId(String token, Long userId) {
        return openApiUserCarAlarmSwitchService.getByUserId(token, userId);
    }


    /* 根据用户id查询所有，国际化由客户端处理 */
    @ApiOperation("APP 获取用户报警开关详情 第三方")
    @ApiImplicitParam(name = "userId", value = "目标用户id", required = false)
    @RequestMapping(value = "/getAllByUserId", method = {RequestMethod.POST, RequestMethod.GET})
    public JsonResult<List<UserCarAlarmSwitchVo>> getAllByUserId(String token, Long userId) {
        return openApiUserCarAlarmSwitchService.getAllByUserId(token, userId);
    }


    /* 添加 */
    @ApiOperation(value = "添加数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token", required = false, dataType = "String"),
            @ApiImplicitParam(name = "UserCarAlarmSwitch", value = "用户车辆平台告警开关", required = false)
    })
    @RequestMapping(value = "/addOrUpdate", method = {RequestMethod.GET, RequestMethod.POST})
    //APP端使用
    public JsonResult<Void> addOrUpdate(String token, UserCarAlarmSwitch userCarAlarmSwitch) {
        return openApiUserCarAlarmSwitchService.addOrUpdate(token, userCarAlarmSwitch);
    }

    /* 批量添加或者更新 */
    @ApiOperation(value = "批量添加或者更新用户车辆告警开关", notes = "批量添加或者更新用户车辆告警开关")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "用户token", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "userId", value = "用户id", required = false, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "openTypes", value = "开启类型列表，多个类型以英文逗号隔开", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "closeTypes", value = "关闭类型列表，多个类型以英文逗号隔开", required = false, dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/addOrUpdateBatch", method = {RequestMethod.POST, RequestMethod.GET})
    //网页端使用
    public JsonResult<Void> addOrUpdateBatch(String token, Long userId, String openTypes, String closeTypes) {
        return openApiUserCarAlarmSwitchService.addOrUpdateBatch(token, userId, openTypes, closeTypes);
    }
}
