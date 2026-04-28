package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.po.TemperatureHumidityAlarm;
import com.swd.ljdw.api.pojo.device.RemoteTemperatureHumidityAlarmDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description TempHumidAlarmConvertor
 * @Author wangyi
 * @Date 2024-11-05
 */
@Mapper
public interface TempHumidAlarmConvertor {
    TempHumidAlarmConvertor INSTANCE = Mappers.getMapper(TempHumidAlarmConvertor.class);
    
    RemoteTemperatureHumidityAlarmDto entityToRemoteDto(TemperatureHumidityAlarm entity);
    
    TemperatureHumidityAlarm remoteDtoToEntity(RemoteTemperatureHumidityAlarmDto dto);
}
