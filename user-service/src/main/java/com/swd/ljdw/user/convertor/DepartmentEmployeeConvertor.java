package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.req.employee.UpdateReqDto;
import com.swd.ljdw.user.entity.po.DepartmentEmployee;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2024/2/21
 */
@Mapper
public interface DepartmentEmployeeConvertor {
    DepartmentEmployeeConvertor INSTANCE = Mappers.getMapper(DepartmentEmployeeConvertor.class);

    DepartmentEmployee fromUpdateReqDto(UpdateReqDto reqDto);
}
