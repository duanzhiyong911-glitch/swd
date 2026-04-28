package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.device.RemoteMachineTypeResDto;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeStaResDto;
import com.swd.ljdw.user.entity.dto.mid.MachineTypeDto;
import com.swd.ljdw.user.entity.dto.mid.MachineTypeStaDto;
import com.swd.ljdw.user.entity.dto.res.MachineTypeResDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface MachineTypeConvertor {

    MachineTypeConvertor INSTANCE = Mappers.getMapper(MachineTypeConvertor.class);

    MachineTypeDto remoteDtoToDto(RemoteMachineTypeResDto remoteMachineTypeResDto);

    List<MachineTypeDto> remoteDtoListToDtoList(List<RemoteMachineTypeResDto> remoteMachineTypeResDtoList);

    MachineTypeStaDto remoteStaDtoToStaDto(RemoteMachineTypeStaResDto remoteMachineTypeStaResDto);

    List<MachineTypeStaDto> remoteStaDtoListToStaDtoList(List<RemoteMachineTypeStaResDto> remoteMachineTypeStaResDtoList);

    List<MachineTypeResDto> RemoteMachineTypeResDtoListToMachineTypeResDtoList(List<RemoteMachineTypeResDto> machineTypeList);
}
