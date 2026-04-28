package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.res.GetDepartmentResDto;
import com.swd.ljdw.user.entity.dto.res.GetDeptOrEmployeeResDto;
import com.swd.ljdw.user.entity.dto.res.GetEnterpriseOrAdminResDto;
import com.swd.ljdw.user.entity.dto.res.department.DeptBriefResDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeBriefResDto;
import com.swd.ljdw.user.service.DepartmentService;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author LSY
 * @since 2024/2/20
 */
@Service
public class SearchServiceImpl implements SearchService {
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Override
    public GetDeptOrEmployeeResDto getDeptOrEmployee(TokenUser user, String queryStr) {
        List<DeptBriefResDto> deptBriefResDtoList = departmentService.getDeptList(user, queryStr);
        List<EmployeeBriefResDto> employeeBriefResDtoList = employeeService.getEmployeeList(user, queryStr);
        return new GetDeptOrEmployeeResDto(deptBriefResDtoList, employeeBriefResDtoList);
    }

    @Override
    public List<GetEnterpriseOrAdminResDto> getEnterpriseOrAdmin(TokenUser tokenUser, String queryStr, Boolean subFlag, Integer limitSize) {
        return enterpriseService.getEnterpriseOrAdmin(tokenUser, queryStr, subFlag, limitSize);
    }

    @Override
    public List<GetDepartmentResDto> getDepartment(TokenUser tokenUser, String queryStr) {
        return departmentService.getDepartment(tokenUser, queryStr);
    }
}
