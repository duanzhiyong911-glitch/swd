package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.req.MachineTypeInsertReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeUpdateReqDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2024/10/22
 */
@Mapper
public interface MachineTypeConvertor {
    MachineTypeConvertor INSTANCE = Mappers.getMapper(MachineTypeConvertor.class);

    MachineTypeReqDto fromMachineTypeInsertReqDto(MachineTypeInsertReqDto machineTypeReqDto);

    MachineTypeReqDto fromMachineTypeUpdateReqDto(MachineTypeUpdateReqDto machineTypeReqDto);
}
