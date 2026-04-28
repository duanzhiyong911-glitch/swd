package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDeptIdDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.Department;
import com.swd.ljdw.general.feign.DepartmentService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private RemoteDepartmentService remoteDepartmentService;

    @Override
    public Department getByDeptId(Long deptId) {
        JsonResult<RemoteDepartmentDto> jsonResult = remoteDepartmentService.getDepartment(deptId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToEntity(val, Department.class))
                .orElse(null);
    }

    @Override
    public List<Department> getListByDeptIds(List<Long> deptIds) {
        RemoteDeptIdDto dto = new RemoteDeptIdDto();
        dto.setDeptIds(deptIds);
        JsonResult<List<RemoteDepartmentDto>> jsonResult = remoteDepartmentService.getListByDeptIds(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, Department.class))
                .orElse(null);
    }

}
