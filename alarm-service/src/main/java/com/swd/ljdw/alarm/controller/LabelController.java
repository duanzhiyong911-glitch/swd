package com.swd.ljdw.alarm.controller;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.alarm.entity.dto.req.LabelAlarmSwitchDto;
import com.swd.ljdw.alarm.entity.dto.req.TempHumidAlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.TempHumidAlarmDto;
import com.swd.ljdw.alarm.entity.dto.res.CarTempHumidAlarmDetail;
import com.swd.ljdw.alarm.entity.dto.res.TempHumidAlarmVo;
import com.swd.ljdw.alarm.entity.po.LabelAlarmSwitch;
import com.swd.ljdw.alarm.feign.CarService;
import com.swd.ljdw.alarm.service.AuthService;
import com.swd.ljdw.alarm.service.LabelAlarmSwitchService;
import com.swd.ljdw.alarm.service.TemperatureHumidityAlarmService;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * @Description LabelController
 * @Author wangyi
 * @Date 2024-07-29
 */

@Api(tags = "子标签管理")
@RestController
@RequestMapping("/alarmLabel")
public class LabelController extends AbstractController{

    @Autowired
    private LabelAlarmSwitchService labelAlarmSwitchService;
    
    @Autowired
    private TemperatureHumidityAlarmService temperatureHumidityAlarmService;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private CarService carService;
    @Autowired
    private RemoteCarFunctionService carFunctionService;
    @Autowired
    private RemoteUserService userService;


    
    @ApiOperation(value = "批量设置子标签报警")
    @PostMapping("/setLabelAlarmBatch")
    public JsonResult<Void> setLabelAlarmBatch(@ApiParam(value = "列表", required = true) @RequestBody LabelAlarmSwitchDto labelAlarmSwitch) {
        List<LabelAlarmSwitch> labelAlarmSwitchList = labelAlarmSwitch.getLabelAlarmSwitch();
        if (CollUtil.isEmpty(labelAlarmSwitchList)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        labelAlarmSwitchService.insertBatch(labelAlarmSwitchList);
        return JsonResponseUtil.succ();
    }
    
    
    @ApiOperation(value = "查询温湿度报警汇总")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetEntId", value = "目标组织id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "groupId", value = "组id", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "startTime", value = "开始时间UTC0", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间UTC0", required = true, dataType = "String"),
            @ApiImplicitParam(name = "pageIndex", value = "页码（默认为1）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageSize", value = "行数（默认为20）", required = false, dataType = "Integer"),
    })
    @PostMapping("/queryTempAndHumidAlarm")
    public JsonResult<TempHumidAlarmVo> queryTempAndHumidAlarm(@RequestBody TempHumidAlarmDto tempHumidAlarmDto) {
        TokenUser user = getTokenUser();
        // 检查间隔不超过31天
        this.check31Days(tempHumidAlarmDto, TempHumidAlarmDto::getStartTime, TempHumidAlarmDto::getEndTime);
        
        // 赋默认值
        tempHumidAlarmDto.setPageIndex(tempHumidAlarmDto.getPageIndex() == null || tempHumidAlarmDto.getPageIndex() <= 0 ? 1 : tempHumidAlarmDto.getPageIndex());
        tempHumidAlarmDto.setPageSize(tempHumidAlarmDto.getPageSize() == null || tempHumidAlarmDto.getPageSize() <= 0 ? 20 : tempHumidAlarmDto.getPageSize());
        tempHumidAlarmDto.setGroupId(tempHumidAlarmDto.getGroupId() == null ? 0 : tempHumidAlarmDto.getGroupId());
        tempHumidAlarmDto.setEntId(tempHumidAlarmDto.getEntId() == null ? user.getEntId() : tempHumidAlarmDto.getEntId());
        
        // 获取查询的carIds
        Long carId = this.getCarIds(user, tempHumidAlarmDto);
        TempHumidAlarmVo tempHumidAlarmVo = temperatureHumidityAlarmService.queryTempAndHumidAlarm(tempHumidAlarmDto, carId);
        return JsonResponseUtil.succ(tempHumidAlarmVo, tempHumidAlarmVo.getAlarmList().size());
    }
    
    @ApiOperation(value = "查询温湿度报警汇总导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetEntId", value = "目标组织id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "groupId", value = "组id", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "startTime", value = "开始时间UTC0", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间UTC0", required = true, dataType = "String"),
    })
    @PostMapping("/queryTempAndHumidAlarmExport")
    @CommonRepeatRequestChecker
    public void queryTempAndHumidAlarmExport(@RequestBody TempHumidAlarmDto tempHumidAlarmDto, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        // 检查间隔不超过31天
        this.check31Days(tempHumidAlarmDto, TempHumidAlarmDto::getStartTime, TempHumidAlarmDto::getEndTime);
        
        // 赋默认值
        tempHumidAlarmDto.setGroupId(tempHumidAlarmDto.getGroupId() == null ? 0 : tempHumidAlarmDto.getGroupId());
        tempHumidAlarmDto.setEntId(tempHumidAlarmDto.getEntId() == null ? user.getEntId() : tempHumidAlarmDto.getEntId());
        
        // 获取查询的carIds
        Long carId = this.getCarIds(user, tempHumidAlarmDto);
        temperatureHumidityAlarmService.queryTempAndHumidAlarmExport(user, tempHumidAlarmDto, carId, response);
    }
    
    @ApiOperation(value = "查询温湿度报警详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "deviceId", value = "设备id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "deviceType", value = "设备类型（0，主设备；1，子标签）默认0", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "startTime", value = "开始时间UTC0", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间UTC0", required = true, dataType = "String"),
            @ApiImplicitParam(name = "mapType", value = "地图编号（默认1）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "filter", value = "是否过滤轨迹飘逸（默认false）", required = false, dataType = "boolean"),
            @ApiImplicitParam(name = "alarmType", value = "超温类型（1，高温；2，低温）不传为全部显示", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageIndex", value = "页码（默认为1）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageSize", value = "行数（默认为20）", required = false, dataType = "Integer"),
    })
    @PostMapping("/queryAlarmDetail")
//    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS, columnKey = "deviceId", columnKeyType = ColumnKeyType.CARID, dependColumn = true, dependColumnKey = "deviceType", dependColumnValue = "0")
    public JsonResult<List<CarTempHumidAlarmDetail>> queryAlarmDetail(@RequestBody TempHumidAlarmDetailDto alarmDetailDto) {
        // 校验时间
        this.check31Days(alarmDetailDto, TempHumidAlarmDetailDto::getStartTime, TempHumidAlarmDetailDto::getEndTime);
        // 校验参数
        Assert.notNull(alarmDetailDto.getDeviceId(), DetailedErrorType.PARAM_IS_NULL, ErrorTranslateCode.CAR_ID_ISNULL.getTransCode());
        Integer deviceType = alarmDetailDto.getDeviceType();
        Assert.notNull(deviceType, DetailedErrorType.PARAM_IS_NULL);
        // 初始化地图类型
        Integer mapType = alarmDetailDto.getMapType();
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        // 初始化分页参数
        alarmDetailDto.setPageIndex(alarmDetailDto.getPageIndex() == null || alarmDetailDto.getPageIndex() <= 0 ? 1 : alarmDetailDto.getPageIndex());
        alarmDetailDto.setPageSize(alarmDetailDto.getPageSize() == null || alarmDetailDto.getPageSize() <= 0 ? 20 : alarmDetailDto.getPageSize());
        return temperatureHumidityAlarmService.checkVersionAndQueryAlarmDetail(alarmDetailDto, mapType);
    }
    
    @ApiOperation(value = "查询温湿度报警详情导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "deviceId", value = "设备id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "deviceType", value = "设备类型（0，主设备；1，子标签）默认0", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "startTime", value = "开始时间UTC0", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间UTC0", required = true, dataType = "String"),
            @ApiImplicitParam(name = "mapType", value = "地图编号（默认1）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "filter", value = "是否过滤轨迹飘逸（默认false）", required = false, dataType = "boolean"),
            @ApiImplicitParam(name = "alarmType", value = "超温类型（1，高温；2，低温）不传为全部显示", required = false, dataType = "Integer"),
    })
    @PostMapping("/queryAlarmDetailExport")
//    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS, columnKey = "deviceId", columnKeyType = ColumnKeyType.CARID, dependColumn = true, dependColumnKey = "deviceType", dependColumnValue = "0")
    @CommonRepeatRequestChecker
    public void queryAlarmDetailExport(@RequestBody TempHumidAlarmDetailDto alarmDetailDto, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        // 校验时间
        this.check31Days(alarmDetailDto, TempHumidAlarmDetailDto::getStartTime, TempHumidAlarmDetailDto::getEndTime);
        // 校验参数
        Assert.notNull(alarmDetailDto.getDeviceId(), DetailedErrorType.PARAM_IS_NULL);
        Integer deviceType = alarmDetailDto.getDeviceType();
        Assert.notNull(deviceType, DetailedErrorType.PARAM_IS_NULL);
        // 初始化地图类型
        Integer mapType = alarmDetailDto.getMapType();
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        temperatureHumidityAlarmService.queryAlarmDetailExport(user, alarmDetailDto, mapType, response);
    }
    
    private Long getCarIds(TokenUser user, TempHumidAlarmDto tempHumidAlarmDto) {
        // 版本校验
        if (!carFunctionService.checkEntVersionCar(SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS,
                tempHumidAlarmDto.getEntId(),
                0,
                tempHumidAlarmDto.getGroupId() == null ? -1L : tempHumidAlarmDto.getGroupId()).getData()) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
        }
        
        // 获取用户id
        if (Objects.equals(user.getUserType(), UserConstant.USER_TYPE_CAR)) {
            // 车辆用户仅看自己
            return user.getUserId();
        }
        return null;
    }
    
    private <T> void check31Days(T dto, Function<T, String> getStartTime, Function<T, String> getEndTime) {
        String startTime = getStartTime.apply(dto);
        String endTime = getEndTime.apply(dto);
        Assert.hasLength(startTime, DetailedErrorType.PARAM_VALUE_ERROR);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_VALUE_ERROR);
        
        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
    }
}
