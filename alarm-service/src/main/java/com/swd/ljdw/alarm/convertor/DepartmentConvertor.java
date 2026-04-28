package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.mid.DepartmentDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/24
 */
@Mapper
public interface DepartmentConvertor {
    DepartmentConvertor INSTANCE = Mappers.getMapper(DepartmentConvertor.class);


    DepartmentDto fromRemoteDto(RemoteDepartmentDto remoteDepartmentDto);

    List<DepartmentDto> fromRemoteDtoList(List<RemoteDepartmentDto> remoteDepartmentDtoList);
}
