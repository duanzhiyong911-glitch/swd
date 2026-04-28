package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.alarm.RemoteMachineAlarmService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.device.RemoteCarDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.AlarmCarSta;
import com.swd.ljdw.general.entity.pojo.AlarmGroupByCar;
import com.swd.ljdw.general.entity.pojo.AlarmGroupByDay;
import com.swd.ljdw.general.entity.pojo.MachineAlarm;
import com.swd.ljdw.general.feign.MachineAlarmService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class MachineAlarmServiceImpl implements MachineAlarmService {

    @Autowired
    private RemoteMachineAlarmService remoteMachineAlarmService;

    @Override
    public List<MachineAlarm> queryDetail(List<Long> carIds, List<Integer> alarmTypesArray, String startTime, String endTime) {
        MachineAlarmQueryDetailDto dto = new MachineAlarmQueryDetailDto();
        dto.setCarIds(carIds);
        dto.setAlarmTypesArray(alarmTypesArray);
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
        JsonResult<List<MachineAlarmVo>> jsonResult = remoteMachineAlarmService.queryDetail(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, MachineAlarm.class))
                .orElse(null);
    }

    @Override
    public List<AlarmGroupByCar> queryGroupByCar(Long entId, List<CarDto> cars, Long carId, String startTime, String endTime) {
        MachineAlarmQueryGroupByCarDto dto = new MachineAlarmQueryGroupByCarDto();
        dto.setEntId(entId);
        dto.setCars(BeanUtil.copyToList(cars, RemoteCarDto.class));
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
        dto.setCarId(carId);
        JsonResult<List<RemoteAlarmGroupByCarVo>> jsonResult = remoteMachineAlarmService.queryGroupByCar(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, AlarmGroupByCar.class))
                .orElse(null);
    }

    @Override
    public List<AlarmGroupByDay> queryGroupByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond) {
        MachineAlarmQueryGroupByDayDto dto = new MachineAlarmQueryGroupByDayDto();
        dto.setCarId(carId);
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
        dto.setTimeZoneSecond(timeZoneSecond);
        JsonResult<List<RemoteAlarmGroupByDayVo>> jsonResult = remoteMachineAlarmService.queryGroupByDay(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, AlarmGroupByDay.class))
                .orElse(null);
    }

    @Override
    public List<AlarmCarSta> staGroupAlarmTypeByCar(List<Integer> alarmTypes, List<Long> carIds, String startTime, String endTime) {
        StaGroupAlarmTypeByCarsDto dto = new StaGroupAlarmTypeByCarsDto();
        dto.setAlarmTypes(alarmTypes);
        dto.setCarIds(carIds);
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
        JsonResult<List<StaGroupAlarmTypeByCarsVo>> jsonResult = remoteMachineAlarmService.staGroupAlarmTypeByCars(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, AlarmCarSta.class))
                .orElse(null);
    }

}
