package com.swd.ljdw.alarm.feign;

import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;

import java.util.List;

/**
 * @Description
 * @Author Jaffer
 */
public interface DepartmentService {

    public RemoteDepartmentDto getDepartment(Long deptId);

    public List<RemoteDepartmentDto> getDepartmentByDeptIdList(List<Long> deptIds);

    List<Long> getChildrenDeptIdsByDeptId(Long deptId, Boolean subFlag, Boolean selfFlag);

    List<Long> getDeptIdsByEntId(Long entId);

}
