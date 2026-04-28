package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.user.entity.dto.req.employee.UpdateReqDto;
import com.swd.ljdw.user.entity.dto.res.GetEmployeeByEntDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeBriefResDto;
import com.swd.ljdw.user.entity.po.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/11/21
 */
@Mapper
public interface EmployeeConvertor {
    EmployeeConvertor INSTANCE = Mappers.getMapper(EmployeeConvertor.class);

    Employee fromEnterpriseCreateReqDto(com.swd.ljdw.user.entity.dto.req.enterprise.CreateReqDto reqDto);

    Employee fromEmployeeCreateReqDto(com.swd.ljdw.user.entity.dto.req.employee.CreateReqDto reqDto);

    Employee fromUpdateReqDto(UpdateReqDto reqDto);

    RemoteEmployeeBriefInfoDto toRemoteEmployeeBriefInfoDto(Employee employee);
    List<RemoteEmployeeBriefInfoDto> toRemoteEmployeeBriefInfoDtoList(List<Employee> employeeList);

    List<GetEmployeeByEntDto> employeeBriefResDtoListToGetEmployeeByEntDtoList(List<EmployeeBriefResDto> employeeList);
}
