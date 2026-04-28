package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchDto;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchVo;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/8
 */
@Mapper
public interface CarAlarmSwitchConvertor {
    CarAlarmSwitchConvertor INSTANCE = Mappers.getMapper(CarAlarmSwitchConvertor.class);

    CarAlarmSwitch fromDto(CarAlarmSwitchDto carAlarmSwitchDto);

    CarAlarmSwitchVo toVo(CarAlarmSwitch carAlarmSwitch);

    List<CarAlarmSwitchVo> toVoList(List<CarAlarmSwitch> carAlarmSwitchList);
}
