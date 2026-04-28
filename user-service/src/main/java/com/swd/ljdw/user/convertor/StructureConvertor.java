package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.res.GetChildStrucResDto;
import com.swd.ljdw.user.entity.dto.res.GetDeviceCountResDto;
import com.swd.ljdw.user.entity.dto.res.department.DepartmentTreeResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseTreeResDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2024/4/19
 */
@Mapper
public interface StructureConvertor {
    StructureConvertor INSTANCE = Mappers.getMapper(StructureConvertor.class);

    @Mappings({
            @Mapping(source = "deptId", target = "id"),
            @Mapping(source = "deptName", target = "name"),
            @Mapping(source = "deptLevel", target = "level"),
            @Mapping(target = "subList", expression = "java(StructureConvertor.INSTANCE.departmentTreeResDtoListToGetChildStrucResDtoList(departmentTree.getSubList()))"),
    })
    GetChildStrucResDto departmentTreeResDtoToGetChildStrucResDto(DepartmentTreeResDto departmentTree);

    List<GetChildStrucResDto> departmentTreeResDtoListToGetChildStrucResDtoList(List<DepartmentTreeResDto> departmentTreeList);

    @Mappings({
            @Mapping(source = "entId", target = "id"),
            @Mapping(source = "entName", target = "name"),
            @Mapping(source = "entLevel", target = "level"),
            @Mapping(target = "subList", expression = "java(StructureConvertor.INSTANCE.enterpriseTreeResDtoListToGetChildStrucResDtoList(enterpriseTree.getSubList()))"),
    })
    GetChildStrucResDto enterpriseTreeResDtoToGetChildStrucResDto(EnterpriseTreeResDto enterpriseTree);

    List<GetChildStrucResDto> enterpriseTreeResDtoListToGetChildStrucResDtoList(List<EnterpriseTreeResDto> enterpriseTreeList);

    @Mappings({
            @Mapping(source = "deptId", target = "id"),
            @Mapping(source = "deptName", target = "name"),
            @Mapping(source = "deptLevel", target = "level")
    })
    GetDeviceCountResDto departmentTreeResDtoToGetDeviceCountResDto(DepartmentTreeResDto departmentTreeResDto);

    @Mappings({
            @Mapping(source = "entId", target = "id"),
            @Mapping(source = "entName", target = "name"),
            @Mapping(source = "entLevel", target = "level")
    })
    GetDeviceCountResDto enterpriseTreeResDtoToGetDeviceCountResDto(EnterpriseTreeResDto enterpriseTreeResDto);
}
