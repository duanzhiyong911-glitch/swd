package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.multimedia.entity.dto.MachineAlarmDto;
import com.swd.ljdw.multimedia.entity.dto.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface MachineAlarmConvertor {

    MachineAlarmConvertor INSTANCE = Mappers.getMapper(MachineAlarmConvertor.class);

    List<MachineAlarmDto> MachineAlarmDtoToRemoteMachineAlarmVo(List<MachineAlarmVo> machineAlarmVo);


}
