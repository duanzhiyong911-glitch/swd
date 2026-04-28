package com.swd.ljdw.device.feign;

import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;

import java.util.List;

/**
 * @Description
 * @Author Jaffer
 */
public interface DepartmentService {

    public RemoteDepartmentDto getDepartment(Long deptId);

    public List<RemoteDepartmentDto> getDepartmentByDeptIdList(List<Long> deptIds);

    List<Long> getChildrenDeptIdsByDeptId(Long deptId, Boolean subFlag, Boolean selfFlag);

}
