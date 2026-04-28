package com.swd.ljdw.user.feign;

import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentEmployeeResDto;
import com.swd.ljdw.api.pojo.user.employee.EmployeeVo;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseEmployeeResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.EmployeeConvertor;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 11:40
 */
@RestController
@RequestMapping("/user-service/employee")
public class RemoteEmployeeServiceImpl implements RemoteEmployeeService {

    @Autowired
    private EmployeeService employeeService;


    @Override
    public EmployeeVo selectByEmployeeId(Long employeeId) {
        return BeanUtil.copyToEntity(employeeService.selectByEmployeeId(employeeId),EmployeeVo.class);
    }

    @Override
    public JsonResult<List<RemoteEmployeeBriefInfoDto>> getSupperAdminOfEnt(Set<Long> entIds) {
        return JsonResponseUtil.succ(EmployeeConvertor.INSTANCE.toRemoteEmployeeBriefInfoDtoList(employeeService.getSupperAdminOfEnt(entIds)));
    }

    @Override
    public JsonResult<RemoteEmployeeBriefInfoDto> getEmployee(Long employeeId) {
        return JsonResponseUtil.succ(EmployeeConvertor.INSTANCE.toRemoteEmployeeBriefInfoDto(employeeService.get(employeeId)));

    }

    @Override
    public JsonResult<List<RemoteEnterpriseEmployeeResDto>> getAllEmployee(List<Long> entIdList) {
        return JsonResponseUtil.succ(employeeService.getAllEmployee(entIdList));
    }

    @Override
    public JsonResult<List<Long>> getAllEmployeeIdByEnt(Long entId) {
        List<Employee> allEmployee = employeeService.getAllEmployee(entId);
        List<Long> employeeIdList = allEmployee.stream()
                .map(Employee::getEmployeeId)
                .collect(Collectors.toList());
        return JsonResponseUtil.succ(employeeIdList);
    }

    @Override
    public JsonResult<List<Long>> getAllEmployeeIdByDept(Long deptId) {
        List<RemoteDepartmentEmployeeResDto> allEmployee = employeeService.getAllEmployeeByDept(Collections.singletonList(deptId));
        List<Long> employeeIdList = allEmployee.stream()
                .map(RemoteDepartmentEmployeeResDto::getEmployeeId)
                .collect(Collectors.toList());
        return JsonResponseUtil.succ(employeeIdList);
    }
    
    @Override
    public JsonResult<List<RemoteEmployeeBriefInfoDto>> getAllEmployeeByIds(List<Long> listUserIds) {
        return JsonResponseUtil.succ(EmployeeConvertor.INSTANCE.toRemoteEmployeeBriefInfoDtoList(employeeService.getByIds(listUserIds)));
    }

    @Override
    public JsonResult<RemoteEmployeeBriefInfoDto> getEmployeeByUserName(String userName) {
        return JsonResponseUtil.succ(EmployeeConvertor.INSTANCE.toRemoteEmployeeBriefInfoDto(employeeService.getByUserName(userName)));
    }

    @Override
    public JsonResult<List<RemoteEmployeeBriefInfoDto>> getEmpList(int pageIndex, int pageSize) {
        return JsonResponseUtil.succ(EmployeeConvertor.INSTANCE.toRemoteEmployeeBriefInfoDtoList(employeeService.getEmpList(pageIndex, pageSize)));
    }
}
