package com.swd.ljdw.alarm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.res.AlarmCarStaVo;
import com.swd.ljdw.alarm.entity.dto.res.AlarmGroupByCarVo;
import com.swd.ljdw.api.pojo.alarm.AlarmGroupByDayVo;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.service.AuthService;
import com.swd.ljdw.alarm.service.MachineAlarmService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.alarm.RemoteMachineAlarmService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.AlarmGroupByCar;
import com.swd.ljdw.api.pojo.alarm.api.CarAlarmDTO;
import com.swd.ljdw.api.pojo.alarm.api.QueryGroupByCarApiDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.AlarmTypeTranslate;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Api(tags = "设备告警")
@RestController
@RequestMapping(RemoteMachineAlarmService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class MachineAlarmController extends AbstractController implements RemoteMachineAlarmService {
    @Autowired
    private MachineAlarmService machineAlarmService;
    @Autowired
    private AuthService authService;

    @Override
    @ApiOperation("根据carId列表查询告警的数量")
    public JsonResult<Integer> getAlarmCountByCarIds(@RequestBody GetAlarmCountByCarIdsDto getAlarmCountByCarIdsDto) {
        List<Long> carIds = getAlarmCountByCarIdsDto.getCarIds();
        Assert.notEmptyCollect(carIds, DetailedErrorType.PARAM_IS_NULL);
        String startTime = getAlarmCountByCarIdsDto.getStartTime();
        Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL);
        String endTime = getAlarmCountByCarIdsDto.getEndTime();
        Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(machineAlarmService.getAlarmCountByCarIds(carIds, startTime, endTime));
    }

    @Override
    public JsonResult<Integer> getEventListTotal(GetEventListPageDto getEventListPageDto) {
        return JsonResponseUtil.succ(machineAlarmService.getEventListTotal(getEventListPageDto));
    }

    @Override
    @ApiOperation("告警数据分页查询，按alarmTime倒序")
    public JsonResult<List<MachineAlarmVo>> getEventListPage(@RequestBody GetEventListPageDto getEventListPageDto) {
        List<MachineAlarmVo> machineAlarmVoPage = machineAlarmService.getEventListPage(getEventListPageDto);
        return JsonResponseUtil.succ(machineAlarmVoPage);
    }

    @Override
    @ApiOperation("告警数据查询，按alarmTime倒序")
    public JsonResult<List<MachineAlarmVo>> getEventList(@RequestBody GetEventListDto getEventListDto) {
        List<MachineAlarmVo> machineAlarmVo = machineAlarmService.getEventList(getEventListDto);
        return JsonResponseUtil.succ(machineAlarmVo);
    }

    @Override
    @ApiOperation("查询多个车辆指定告警类型的数量统计")
    public JsonResult<List<StaGroupAlarmTypeByCarsVo>> staGroupAlarmTypeByCars(StaGroupAlarmTypeByCarsDto staGroupAlarmTypeByCarsDto) {
        return JsonResponseUtil.succ(machineAlarmService.staGroupAlarmTypeByCars(staGroupAlarmTypeByCarsDto));
    }

    @Override
    @PostMapping("/queryDetail")
    public JsonResult<List<MachineAlarmVo>> queryDetail(@RequestBody MachineAlarmQueryDetailDto dto) {
        List<MachineAlarm> machineAlarms = machineAlarmService.queryDetail(dto.getCarIds(), dto.getAlarmTypesArray(), dto.getStartTime(), dto.getEndTime());
        return JsonResponseUtil.succ(BeanUtil.copyToList(machineAlarms, MachineAlarmVo.class));
    }

    @Override
    @PostMapping("/queryGroupByCar")
    public JsonResult<List<RemoteAlarmGroupByCarVo>> queryGroupByCar(@RequestBody MachineAlarmQueryGroupByCarDto dto) {
        List<AlarmGroupByCarVo> alarmGroupByCarVos = machineAlarmService.queryGroupByCar(dto.getEntId(), BeanUtil.copyToList(dto.getCars(), CarVo.class), dto.getCarId(), dto.getStartTime(), dto.getEndTime());
        return JsonResponseUtil.succ(BeanUtil.copyToList(alarmGroupByCarVos, RemoteAlarmGroupByCarVo.class));
    }

    @Override
    @PostMapping("/queryGroupByDay")
    public JsonResult<List<RemoteAlarmGroupByDayVo>> queryGroupByDay(@RequestBody MachineAlarmQueryGroupByDayDto dto) {
        List<AlarmGroupByDayVo> alarmGroupByDayVos = machineAlarmService.queryGroupByDay(dto.getCarId(), dto.getStartTime(), dto.getEndTime(), dto.getTimeZoneSecond());
        return JsonResponseUtil.succ(BeanUtil.copyToList(alarmGroupByDayVos, RemoteAlarmGroupByDayVo.class));
    }
    
    @Override
    public JsonResult<List<Long>> getExitCarIds(GetEventListPageDto reqDto) {
        return machineAlarmService.getExitCarIds(reqDto);
    }

    @Override
    public JsonResult<List<AlarmGroupByCar>> queryGroupByCarApi(QueryGroupByCarApiDto queryGroupByCarApiDto) {
        TokenUser user = queryGroupByCarApiDto.getUser();
        Assert.hasLength(queryGroupByCarApiDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(queryGroupByCarApiDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);

        Long diffDays = DateTimeUtil.diffDays(queryGroupByCarApiDto.getEndTime(), queryGroupByCarApiDto.getStartTime());
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        if (queryGroupByCarApiDto.getGroupId() == null) { //默认分组
            queryGroupByCarApiDto.setGroupId(0L);
        }
        if (queryGroupByCarApiDto.getUserId() == null) {
            queryGroupByCarApiDto.setUserId(user.getUserId());
        }

        /**权限判断*/
        authService.checkEntAuth(user, queryGroupByCarApiDto.getUserId());

        Page<AlarmGroupByCar> page = machineAlarmService.queryGroupByCarApi(queryGroupByCarApiDto);

        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.alarm.api.MachineAlarm>> queryDetailApi(CarAlarmDTO carAlarmDTO) {
        TokenUser user = carAlarmDTO.getUser();
        String startTime = carAlarmDTO.getStartTime();
        String endTime = carAlarmDTO.getEndTime();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);

        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);

        }
        Integer mapType = carAlarmDTO.getMapType();
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }

        Integer rowCount = carAlarmDTO.getRowCount();
        Integer pageNO = carAlarmDTO.getPageNO();
        if (rowCount == null) {
            rowCount = 20;
        }
        if (pageNO == null) {
            pageNO = 1;
        }

        Long carId = carAlarmDTO.getCarId();
        /** 判断是否单车用户 */
        if (UserConstant.USER_TYPE_CAR == user.getUserType()) {
            carId = user.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }

        String alarmTypes = carAlarmDTO.getAlarmTypes();
        List<Integer> alarmTypesArray = null;
        if (alarmTypes != null) {
            alarmTypesArray = StringUtil.getIntegerList(alarmTypes);
            for (Integer alarm : alarmTypesArray){
                if (alarm.equals(AlarmTypeTranslate.DISASSEMBLE_ALARM.getType())){
                    alarmTypesArray.add(AlarmTypeTranslate.LIGHT_SENSING_ALARM.getType());
                    alarmTypesArray.add(AlarmTypeTranslate.DISMANTAL_ALARM.getType());
                    break;
                }
            }
        }

        /**权限判断*/
        authService.checkDeviceAuth(user, carId);

        Page<com.swd.ljdw.api.pojo.alarm.api.MachineAlarm> page = machineAlarmService.queryDetailApi(carId, alarmTypesArray, startTime, endTime, rowCount, pageNO, mapType, user.getUserName());
        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
    }
    
    @Override
    public JsonResult<List<MachineAlarmVo>> staMachineAlarmByCarsAndType(StaGroupAlarmTypeByCarsDto build) {
        return JsonResponseUtil.succ(machineAlarmService.staMachineAlarmByCarsAndType(build));
    }

    @Override
    public JsonResult<AlarmDrivingStaVo> handleDriveOverViewFeign(String startTime, String endTime, Long carId) {
        // 创建返回参数
        AlarmDrivingStaVo alarmDrivingStaVo = new AlarmDrivingStaVo(0, 0, 0);
        // 查询报警记录
        List<AlarmCarStaVo> alarmCarStaVoList = machineAlarmService.staDrivingByCar(carId, startTime, endTime);
        if (alarmCarStaVoList == null) {
            return JsonResponseUtil.succ(alarmDrivingStaVo);
        }
        // 汇总报警记录
        for (AlarmCarStaVo alarmCarStaVo : alarmCarStaVoList) {
            if (AlarmTypeConstant.ALARM_TYPE_ACCELERATION.equals(alarmCarStaVo.getAlarmType())) {
                alarmDrivingStaVo.setAccelerationCount(alarmDrivingStaVo.getAccelerationCount() + alarmCarStaVo.getAlarmCount());
            }
            if (AlarmTypeConstant.ALARM_TYPE_SHARP_TURN.equals(alarmCarStaVo.getAlarmType())) {
                alarmDrivingStaVo.setSharpturnCount(alarmDrivingStaVo.getSharpturnCount() + alarmCarStaVo.getAlarmCount());
            }
            if (AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN.equals(alarmCarStaVo.getAlarmType())) {
                alarmDrivingStaVo.setSlowdownCount(alarmDrivingStaVo.getSlowdownCount() + alarmCarStaVo.getAlarmCount());
            }
        }
        return JsonResponseUtil.succ(alarmDrivingStaVo);
    }
}
