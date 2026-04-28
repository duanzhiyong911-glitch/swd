package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.mid.MachineManageAliasSearchDto;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasInsertReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasSearchReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasUpdateReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeAlias;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2024/10/23
 */
@Mapper
public interface MachineTypeAliasConvertor {
    MachineTypeAliasConvertor INSTANCE = Mappers.getMapper(MachineTypeAliasConvertor.class);

    MachineTypeAlias fromMachineManageAliasInsertReqDto(MachineManageAliasInsertReqDto machineManageAliasInsertReqDto);

    MachineTypeAlias fromMachineManageAliasUpdateReqDto(MachineManageAliasUpdateReqDto machineManageAliasUpdateReqDto);

    @Mappings({
            @Mapping(source = "entId", target = "entId"),
            @Mapping(source = "machineManageAliasSearchReqDto.machineTypeName", target = "machineTypeName"),
            @Mapping(source = "machineManageAliasSearchReqDto.alias", target = "alias"),
    })
    MachineManageAliasSearchDto machineManageAliasSearchDtofromMachineManageAliasSearchReqDto(Long entId, MachineManageAliasSearchReqDto machineManageAliasSearchReqDto);
}
