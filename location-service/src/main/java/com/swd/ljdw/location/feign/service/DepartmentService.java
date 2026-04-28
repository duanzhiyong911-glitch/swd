package com.swd.ljdw.location.feign.service;


import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;

import java.util.List;

public interface DepartmentService {
    List<Long> getChildrenDeptIdsByDeptId(Long deptId, Boolean subFlag, Boolean selfFlag);

    List<RemoteDepartmentDto> getDepartmentByPage(int pageIndex, int pageSize);

}
