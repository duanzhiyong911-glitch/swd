package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.req.SupervisorQueryDto;
import com.swd.ljdw.user.entity.dto.res.SupervisorResDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeBriefResDto;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.service.DepartmentService;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.SupervisorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/6/20
 */
@Service
public class SupervisorServiceImpl implements SupervisorService {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private EnterpriseService enterpriseService;

    @Override
    public List<SupervisorResDto> querySupervisor(SupervisorQueryDto supervisorQueryDto, Long entId) {
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);
        List<EmployeeBriefResDto> employeeBriefResDtos = employeeService.getSupervisorByEntId(enterprise.getParentLink(), supervisorQueryDto);
        return employeeBriefResDtos.stream().map(SupervisorResDto::convert).distinct().collect(Collectors.toList());
    }
}
