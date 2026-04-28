package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmService;
import com.swd.ljdw.api.pojo.alarm.AlarmCountVo;
import com.swd.ljdw.api.pojo.alarm.CarAlarmStaByAlarmTypeDto;
import com.swd.ljdw.api.pojo.alarm.api.CarAlarm;
import com.swd.ljdw.api.pojo.alarm.api.GetNotReadByUserPageDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteAlarmReqDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFence;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.controller.AbstractController;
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

/**
 * @Description OpenApiCarAlarmController
 * @Author wangyi
 * @Date 2025-02-17
 */
@RestController
@Slf4j
@Api(value = "开放api车辆报警接口")
@RequestMapping("openapi/carAlarm")
public class OpenApiCarAlarmController extends AbstractController {
    
    @Autowired
    private RemoteCarAlarmService carAlarmService;
    
    /* 根据用户查询 */
    //	@RequiresPermissions("monitor:alarm:list")
    @ApiOperation("查询目标用户未读告警消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "targetUserId", value = "目标用户id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "focus", value = "是否关注（默认为false）", required = false, dataType = "Boolean"),
            @ApiImplicitParam(name = "alarmTypes", value = "告警类型id（多个逗号分隔）", required = false, dataType = "String"),
            @ApiImplicitParam(name = "topSize", value = "限制数量（默认100）", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/getNotReadByUser", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarAlarm>> getNotReadByUser(String token, Integer topSize, Integer mapType, Boolean focus, String alarmTypes, Long targetUserId, Boolean nameFlag) {
        return carAlarmService.getNotReadByUserFeign(topSize, mapType, focus, alarmTypes, targetUserId, nameFlag);
    }
    
    /* 根据用户查询 */
    @ApiOperation("分页查询当前用户未读告警消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "mapType", value = "地图类型", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "focus", value = "是否关注（默认为false）", required = false, dataType = "Boolean"),
            @ApiImplicitParam(name = "alarmTypes", value = "告警类型id（多个逗号分隔）", required = false, dataType = "String"),
            @ApiImplicitParam(name = "rowCount", value = "请求页数（默认第一页）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageNO", value = "每页显示数量（默认20）", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/getNotReadByUserPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarAlarm>> getNotReadByUserPage(String token, Integer mapType, Boolean focus, String alarmTypes, Integer rowCount, Integer pageNO) {
        
        TokenUser user = getTokenUser();
        
        GetNotReadByUserPageDto getNotReadByUserPageDto = new GetNotReadByUserPageDto(mapType, focus, alarmTypes, user);
        getNotReadByUserPageDto.setPageIndex(pageNO);
        getNotReadByUserPageDto.setPageSize(rowCount);
        return carAlarmService.getNotReadByUserPageApi(getNotReadByUserPageDto);
    }
    
    /* 根据车辆id查询 */
    @ApiOperation("根据车辆Id查询告警消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "用户id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", required = false, dataType = "Integer"),
    })
    @RequestMapping(value = "/getNotReadByUserCarId", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<List<CarAlarm>> getNotReadByUserCarId(String token, Long carId, Integer mapType) {
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        TokenUser user = getTokenUser();
        return carAlarmService.getNotReadByUserCarIdApi(user, carId, mapType);
    }

    /* 更新为已经读 */
    @OperationLog(module = BusinessType.ALARM, action = OperationType.DELETE)
    @ApiOperation(value = "更新告警消息为已读")
    @ApiImplicitParam(name = "alarmId", value = "告警ID")
    @RequestMapping(value = "/updateRead", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> updateRead(String token, String alarmId) {
        /* 校验 */
        Assert.notNull(alarmId, ErrorTranslateCode.ALARM_ID_ISNULL);
        return carAlarmService.updateReadApi(alarmId);
    }

    @ApiOperation("获取车辆告警消息")
    @ApiImplicitParam(name = "params", value = "告警消息入参", dataTypeClass = RemoteAlarmReqDto.class)
    @RequestMapping(value = "/getAllByPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarAlarm>> getAllByPage(String token, RemoteAlarmReqDto params) {
        return carAlarmService.getAllByPageForApi(params);
    }

    /* 更新为非新 */
    @ApiOperation("updateOld")
    @RequestMapping(value = "/updateOld", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> updateOld(String token, String alarmIds) {
        return carAlarmService.updateOldForApi(alarmIds);
    }

    /* 根据告警类型查找 */
    @ApiOperation(value = "根据告警类型查找统计信息")
    @RequestMapping(value = "/staByAlarmType", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<List<AlarmCountVo>> staByAlarmType(String token) {
        TokenUser user = getTokenUser();
        /**告警分组统计数据*/
        CarAlarmStaByAlarmTypeDto carAlarmStaByAlarmTypeDto = new CarAlarmStaByAlarmTypeDto();
        carAlarmStaByAlarmTypeDto.setUserType(FkIdType.fromUserType(user.getUserType()));
        carAlarmStaByAlarmTypeDto.setUserId(user.getUserId());
        return carAlarmService.staByAlarmTypeApi(carAlarmStaByAlarmTypeDto);
    }


}
