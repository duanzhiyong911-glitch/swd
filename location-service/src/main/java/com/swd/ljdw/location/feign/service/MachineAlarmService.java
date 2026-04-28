package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import com.swd.ljdw.location.feign.dto.AlarmCarStaDto;

import java.util.List;

/**
 * 设备告警service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface MachineAlarmService {  

    Integer getAlarmCountByCarIds(List<Long> carIds, String startTime, String endTime);
    List<AlarmCarStaDto> staGroupAlarmTypeByCar(List<Integer> alarmTypes,Long carId, String startTime, String endTime);
    List<AlarmCarStaDto> staGroupAlarmTypeByCars(List<Integer> alarmTypes,List<Long> carIds, String startTime, String endTime);
    
    List<MachineAlarmVo> staMachineAlarmByCarsAndType(List<Integer> alarmTypes, List<Long> carIds, String startTime, String endTime);
}