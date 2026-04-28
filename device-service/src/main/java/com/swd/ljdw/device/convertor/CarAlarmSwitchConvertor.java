package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchVo;
import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 16:05
 */
@Mapper
public interface CarAlarmSwitchConvertor {

    CarAlarmSwitchConvertor INSTANCE = Mappers.getMapper(CarAlarmSwitchConvertor.class);

    CarAlarmSwitchDto remoteVoToDto(CarAlarmSwitchVo carAlarmSwitchVo);

    List<CarAlarmSwitchDto> remoteVoListToDtoList(List<CarAlarmSwitchVo> carAlarmSwitchVoList);

    com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchDto dtoToRemoteDto(CarAlarmSwitchDto carAlarmSwitchDto);

    List<com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchDto> dtoListToRemoteDtoList(List<CarAlarmSwitchDto> carAlarmSwitchDto);

}
