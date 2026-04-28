package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.req.AlarmDetailDto;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.api.pojo.alarm.api.RemoteS711LAlarmDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteS711LAlarmVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author LSY
 * @since 2025/1/2
 */
@Mapper
public interface AlarmDetailConvertor {
    AlarmDetailConvertor INSTANCE = Mappers.getMapper(AlarmDetailConvertor.class);

    AlarmDetailDto S711LAlarmDtoToAlarmDetailDto(RemoteS711LAlarmDto alarmDto);

    RemoteS711LAlarmVo carAlarmToS711LAlarmVo(CarAlarm carAlarm);
}
