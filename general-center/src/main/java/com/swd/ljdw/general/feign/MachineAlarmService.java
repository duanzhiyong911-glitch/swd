package com.swd.ljdw.general.feign;

import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.AlarmCarSta;
import com.swd.ljdw.general.entity.pojo.AlarmGroupByCar;
import com.swd.ljdw.general.entity.pojo.AlarmGroupByDay;
import com.swd.ljdw.general.entity.pojo.MachineAlarm;

import java.util.List;

/**
 * @author zcone
 */
public interface MachineAlarmService {

    List<MachineAlarm> queryDetail(List<Long> carIds, List<Integer> alarmTypesArray, String startTime, String endTime);

    List<AlarmGroupByCar> queryGroupByCar(Long entId, List<CarDto> cars, Long carId, String startTime, String endTime);

    List<AlarmGroupByDay> queryGroupByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond);

    List<AlarmCarSta> staGroupAlarmTypeByCar(List<Integer> alarmTypes, List<Long> carIds, String startTime, String endTime);

}
