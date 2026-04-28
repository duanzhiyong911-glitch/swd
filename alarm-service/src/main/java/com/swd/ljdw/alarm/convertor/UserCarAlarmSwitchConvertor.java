package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitchDto;
import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitchVo;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/14
 */
@Mapper
public interface UserCarAlarmSwitchConvertor {
    UserCarAlarmSwitchConvertor INSTANCE = Mappers.getMapper(UserCarAlarmSwitchConvertor.class);

    UserCarAlarmSwitchVo toVo(UserCarAlarmSwitch userCarAlarmSwitch);

    List<UserCarAlarmSwitchVo> toVoList(List<UserCarAlarmSwitch> userCarAlarmSwitchList);

    UserCarAlarmSwitch fromDto(UserCarAlarmSwitchDto userCarAlarmSwitchDto);

    List<UserCarAlarmSwitch> fromDtoList(List<UserCarAlarmSwitchDto> userCarAlarmSwitchDtoList);
}
