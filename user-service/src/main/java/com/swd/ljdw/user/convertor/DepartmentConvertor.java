package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.user.entity.dto.req.department.CreateReqDto;
import com.swd.ljdw.user.entity.dto.res.department.*;
import com.swd.ljdw.user.entity.po.Department;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/11/30
 */
@Mapper
public interface DepartmentConvertor {
    DepartmentConvertor INSTANCE = Mappers.getMapper(DepartmentConvertor.class);

    Department fromCreateReqDto(CreateReqDto reqDto);

    BriefResDto toResDto(Department department);

    Department fromUpdateReqDto(UpdateReqDto reqDto);

    DepartmentTreeResDto toDepartmentTreeResDto(Department department);
    List<DepartmentTreeResDto> toDepartmentTreeResDtoList(List<Department> departmentList);

    RemoteDepartmentDto toRemoteDepartmentDto(Department department);

    List<RemoteDepartmentDto> toRemoteDepartmentDtoList(List<Department> departmentList);

    DeptBriefResDto toDeptBriefResDto(Department department);
    List<DeptBriefResDto> toDeptBriefResDtoList(List<Department> departmentList);

    List<StatisticResDto> getDeptManagementPageResDtoListToStatisticResDtoList(List<GetDeptManagementResDto> getDeptManagementResDtoList);

    GetDeptManagementResDto toGetDeptManagementResDto(Department department);
}
