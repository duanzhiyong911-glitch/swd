package com.swd.ljdw.general.feign;

import com.swd.ljdw.api.pojo.user.department.RemoteDeptIdDto;
import com.swd.ljdw.general.entity.pojo.Department;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zcone
 */
public interface DepartmentService {

    Department getByDeptId(Long deptId);

    List<Department> getListByDeptIds(List<Long> deptIds);

}
