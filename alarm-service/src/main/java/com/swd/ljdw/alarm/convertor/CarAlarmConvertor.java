package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.req.AlarmReqDto;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.api.pojo.alarm.api.RemoteAlarmReqDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description CarAlarmConvertor
 * @Author wangyi
 * @Date 2025-02-17
 */
@Mapper
public interface CarAlarmConvertor {
    CarAlarmConvertor INSTANCE = Mappers.getMapper(CarAlarmConvertor.class);
    
    List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> dtoToRemote(List<CarAlarm> carAlarms);

    @Mappings({
            @Mapping(target = "pageSize", source = "rowCount"),
            @Mapping(target = "pageIndex", source = "pageNO")
    })
    AlarmReqDto remoteAlarmReqDtoToAlarmReqDto(RemoteAlarmReqDto params);

    com.swd.ljdw.api.pojo.alarm.api.CarAlarm carAlarmToApiCarAlarm(CarAlarm carAlarm);
}
