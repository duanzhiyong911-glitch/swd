package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.feign.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class DepartmentServiceImpl implements DepartmentService {
    @Autowired
    private RemoteDepartmentService departmentService;

    @Override
    public List<Long> getChildrenDeptIdsByDeptId(Long deptId, Boolean subFlag, Boolean selfFlag) {
        JsonResult<List<Long>> result = departmentService.getChildrenDeptIdsByDeptId(deptId, subFlag, selfFlag);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteDepartmentDto> getDepartmentByPage(int pageIndex, int pageSize) {
        JsonResult<List<RemoteDepartmentDto>> result = departmentService.getDepartmentByPage(pageIndex, pageSize);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

}
