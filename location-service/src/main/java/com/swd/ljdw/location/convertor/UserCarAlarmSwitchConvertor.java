package com.swd.ljdw.location.convertor;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author LSY
 * @since 2023/8/14
 */
@Mapper
public interface UserCarAlarmSwitchConvertor {
    UserCarAlarmSwitchConvertor INSTANCE = Mappers.getMapper(UserCarAlarmSwitchConvertor.class);

//    UserCarAlarmSwitchVo toVo(UserCarAlarmSwitch userCarAlarmSwitch);
//
//    List<UserCarAlarmSwitchVo> toVoList(List<UserCarAlarmSwitch> userCarAlarmSwitchList);
//
//    UserCarAlarmSwitch fromDto(UserCarAlarmSwitchDto userCarAlarmSwitchDto);
//
//    List<UserCarAlarmSwitch> fromDtoList(List<UserCarAlarmSwitchDto> userCarAlarmSwitchDtoList);
}
