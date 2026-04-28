package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.req.CarAlarmDTO;
import org.mapstruct.Mapper;

/**
 * @Description AlarmStaConvertor
 * @Author wangyi
 * @Date 2025-02-15
 */
@Mapper
public interface AlarmStaConvertor {
    AlarmStaConvertor INSTANCE = org.mapstruct.factory.Mappers.getMapper(AlarmStaConvertor.class);
    
    CarAlarmDTO remoteCarAlarmDTOToLocal(com.swd.ljdw.api.pojo.alarm.api.CarAlarmDTO carAlarmDTO);
}
