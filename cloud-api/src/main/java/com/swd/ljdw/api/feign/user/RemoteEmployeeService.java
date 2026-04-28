package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.employee.EmployeeVo;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseEmployeeResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 11:30
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = "/user-service/employee")
public interface RemoteEmployeeService {
    @GetMapping("/selectByEmployeeId")
    EmployeeVo selectByEmployeeId(@RequestParam("employeeId") Long employeeId);

    @GetMapping("/getAdminOfEnt")
    JsonResult<List<RemoteEmployeeBriefInfoDto>> getSupperAdminOfEnt(@RequestBody Set<Long> entIds);

    @GetMapping("/getEmployee")
    JsonResult<RemoteEmployeeBriefInfoDto> getEmployee(@RequestParam("employeeId") Long employeeId);

    @PostMapping("/getAllEmployee")
    JsonResult<List<RemoteEnterpriseEmployeeResDto>> getAllEmployee(@RequestBody List<Long> deptIdList);

    @GetMapping("/getAllEmployeeIdByEnt")
    JsonResult<List<Long>> getAllEmployeeIdByEnt(@RequestParam("entId") Long entId);

    @GetMapping("/getAllEmployeeIdByDept")
    JsonResult<List<Long>> getAllEmployeeIdByDept(@RequestParam("deptId") Long deptId);
    
    @PostMapping("/getAllEmployeeByIds")
    JsonResult<List<RemoteEmployeeBriefInfoDto>> getAllEmployeeByIds(@RequestBody List<Long> listUserIds);

    @GetMapping("/getEmployeeByUserName")
    JsonResult<RemoteEmployeeBriefInfoDto> getEmployeeByUserName(@RequestParam("userName") String userName);

    @GetMapping("/getEmpList")
    JsonResult<List<RemoteEmployeeBriefInfoDto>> getEmpList(@RequestParam("pageIndex") int pageIndex, @RequestParam("pageSize") int pageSize);
}
