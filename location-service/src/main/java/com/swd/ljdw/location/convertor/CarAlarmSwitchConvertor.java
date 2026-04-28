package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchVo;
import com.swd.ljdw.location.feign.dto.CarAlarmSwitchDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author LSY
 * @since 2023/8/8
 */
@Mapper
public interface CarAlarmSwitchConvertor {
    CarAlarmSwitchConvertor INSTANCE = Mappers.getMapper(CarAlarmSwitchConvertor.class);
    CarAlarmSwitchDto voToDto(CarAlarmSwitchVo carAlarmSwitchDto);
}
