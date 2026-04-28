package com.swd.ljdw.alarm.controller.fleet;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.controller.AbstractController;
import com.swd.ljdw.alarm.entity.dto.req.AlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.AlarmReqDto;
import com.swd.ljdw.alarm.entity.dto.req.AlarmRequestDto;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.service.CarAlarmService;
import com.swd.ljdw.alarm.service.CarAlarmSwitchService;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 车队版 设备告警消息
 *
 * @author huangjd
 * @date 2024/7/2 11:19
 */
@Api(tags = "车队版设备告警消息")
@RestController
@RequestMapping("/fleet/carAlarm")
public class FleetCarAlarmController extends AbstractController {
    @Autowired
    private CarAlarmService carAlarmService;
    @Autowired
    private CarAlarmSwitchService carAlarmSwitchService;

    /**
     * 获取车辆告警信息
     *
     * @author: saiuna
     * @Date: 2020/10/10  10:31
     */
    @ApiOperation("获取车辆告警消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "isNew", value = "1 未读， 0已读", required = false, dataType = "Boolean"),
            @ApiImplicitParam(name = "alarmType", value = "参考字典-告警类型", required = false, dataType = "int"),
            @ApiImplicitParam(name = "mapType", value = "默认百度", required = false, dataType = "int"),
            @ApiImplicitParam(name = "machineName", value = "设备名称", required = false, dataType = "String"),
            @ApiImplicitParam(name = "alarmTypeArray", value = "报警类型", required = false, dataType = "数组"),
            @ApiImplicitParam(name = "searchValue", value = "支持按“设备名称”、“车牌号”、“IMEI”进行查询", required = false, dataType = "String"),
            @ApiImplicitParam(name = "startTime", value = "开始日期", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束日期", required = false, dataType = "String"),
            @ApiImplicitParam(name = "rowCount", value = "页面大小 默认20", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageNO", value = "页下标 默认1", required = false, dataType = "String")
    })
    @RequestMapping(value = "/getAllByPage", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult getAllByReadFlag(AlarmReqDto params) {
        TokenUser user = getTokenUser();
        IPage<CarAlarm> allByPage = carAlarmService.getAllByPage(params, user);
        List<CarAlarm> data = allByPage.getRecords();
        int count = (int) allByPage.getTotal();
        JsonResult<List<CarAlarm>> result = JsonResponseUtil.succ(data);
        result.setTotal(count);
        result.setPageSize(params.getPageSize());
        result.setPageIndex(params.getPageIndex());
        return result;
    }

    @ApiOperation("批量已读报警消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ids", value = "消息编号, 以逗号隔开", required = true, dataType = "String")
    })
    @RequestMapping(value = "/updateReadByIds", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult updateReadByIds(@RequestParam("ids") String ids) {
        Assert.hasLength(ids, DetailedErrorType.PARAM_IS_NULL);

        TokenUser user = getTokenUser();
        carAlarmService.updateReadBatch(ids, user.getUserId(), user.getUserType());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("根据ids删除报警消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ids", value = "消息编号，以逗号隔开", required = true)
    })
    @RequestMapping(value = "/deleteByIds", method = {RequestMethod.POST})
    public JsonResult deleteByIds(@RequestParam("ids") String ids) {
        Assert.hasLength(ids, DetailedErrorType.PARAM_IS_NULL);

        TokenUser user = getTokenUser();
        carAlarmService.deleteBatch(ids, user.getUserId(), user.getUserType());
        return JsonResponseUtil.succ();
    }

    /**
     * 根据车辆id分页查询
     *
     * @param req 请求参数
     * @return carAlarms
     */
    @ApiOperation("根据车辆id分页查询（支持告警类型和时间）")
    @ApiImplicitParam(name = "req", value = "告警详单参数")
    @PostMapping("/getByCarIdPage")
    @FunctionVersionCheck(columnKey = "carId", columnKeyType = ColumnKeyType.CARID, functionId = SaasFunctionIdConstant.SAAS_FUNCTION_ALARM_SETTING)
    public JsonResult<List<CarAlarm>> getByCarIdPage(@RequestBody @Validated AlarmDetailDto req) {
        TokenUser user = getTokenUser();
        req.setMapType(req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType());
        if (Objects.isNull(req.getPageIndex())){
            req.setPageIndex(1);
        }
        if (Objects.isNull(req.getPageSize())){
            req.setPageSize(20);
        }
        IPage<CarAlarm> carAlarmPage = carAlarmService.getByCarIdPage(user,req);
        List<CarAlarm> carAlarms = carAlarmPage.getRecords();
        JsonResult<List<CarAlarm>> jsonResult = JsonResponseUtil.succ(carAlarms);
        jsonResult.setTotal(Math.toIntExact(carAlarmPage.getTotal()));
        jsonResult.setPageIndex(req.getPageIndex());
        jsonResult.setPageSize(req.getPageSize());
        return jsonResult;
    }

    @ApiOperation("告警消息全部已读")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "alarmType", value = "告警类型", required = true, dataType = "Integer")
    })
    @RequestMapping(value = "/updateReadAll", method = {RequestMethod.POST})
    public JsonResult updateReadAll( Integer alarmType) {
        TokenUser user = getTokenUser();
        int result=carAlarmService.updateReadAll(user.getUserId(), user.getUserType(), alarmType);
        return JsonResponseUtil.succ(result>=1? ResponseCode.SUCC:ResponseCode.FAIL);
    }

    @ApiOperation(value = "停车-位移报警开关")
    @PostMapping(value = "/setCarMoveAlarm")
    @FunctionVersionCheck(columnKey = "carId", columnKeyType = ColumnKeyType.CARID, functionId = SaasFunctionIdConstant.SAAS_FUNCTION_ALARM_SETTING)
    public JsonResult<Void> setCarMoveAlarm(@RequestBody AlarmRequestDto alarmRequestDto) {
        Assert.notNull(alarmRequestDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        // 判断是否已经存在
        CarAlarmSwitch carAlarmSwitchDB = carAlarmSwitchService.getByCarIdAndType(alarmRequestDto.getCarId(), CarAlarmSwitchConstant.CAR_MOVED_SWITCH);
        if (carAlarmSwitchDB != null) {
            carAlarmSwitchDB.setIsOpen(Objects.equals(alarmRequestDto.getOpenStatus(), 1) ? Boolean.TRUE : Boolean.FALSE);
            carAlarmSwitchService.update(carAlarmSwitchDB);
        } else {
            CarAlarmSwitch carAlarmSwitch = new CarAlarmSwitch();
            carAlarmSwitch.setCarId(alarmRequestDto.getCarId());
            carAlarmSwitch.setType(CarAlarmSwitchConstant.CAR_MOVED_SWITCH);
            carAlarmSwitch.setIsOpen(Objects.equals(alarmRequestDto.getOpenStatus(), 1) ? Boolean.TRUE : Boolean.FALSE);
            carAlarmSwitch.setValue("");
            carAlarmSwitchService.insert(carAlarmSwitch);
        }
        return JsonResponseUtil.succ();
    }
}
