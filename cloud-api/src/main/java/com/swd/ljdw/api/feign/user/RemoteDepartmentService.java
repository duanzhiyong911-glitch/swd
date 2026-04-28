package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.department.GetDepartmentByDeptIdListReqDto;
import com.swd.ljdw.api.pojo.user.department.GetDeptIdListReqDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDeptIdDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/6
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteDepartmentService.PATH)

public interface RemoteDepartmentService {
    String PATH = "/department";

    @PostMapping("/getDeptIdListByUser")
    JsonResult<List<Long>> getDeptIdListByUser(@RequestBody GetDeptIdListReqDto getDeptIdListReqDto);

    /**
     * 查询部门id列表(角色权限)
     * @param employeeId 用户id
     * @param deptId 所属部门id
     * @param entId 所属组织id
     * @return 部门id列表
     */
    @PostMapping("/getDeptIdListByRole")
    JsonResult<List<Long>> getDeptIdListByRole(@RequestParam("employeeId") Long employeeId,@RequestParam("deptId") Long deptId,@RequestParam("entId") Long entId);

    @PostMapping("/getDeptIdListByDeptId")
    JsonResult<List<Long>> getDeptIdListByDeptId(@RequestParam("deptId") long deptId);

    @GetMapping("/getDepartment")
    JsonResult<RemoteDepartmentDto> getDepartment(@RequestParam("deptId") Long deptId);

    @GetMapping("/getDepartmentByPage")
    JsonResult<List<RemoteDepartmentDto>> getDepartmentByPage(@RequestParam("pageIndex") Integer pageIndex, @RequestParam("pageSize") Integer pageSize);

    @GetMapping("/getDeptIdByEmployeeId")
    JsonResult<Long> getDeptIdByEmployeeId(@RequestParam("employeeId") Long employeeId);

    @GetMapping("/getDeptListByUser")
    JsonResult<List<RemoteDepartmentDto>> getDeptListByUser(@RequestParam("employeeId") Long employeeId);

    @GetMapping("/getDeptBrief")
    RemoteDepartmentDto getDeptBrief(@RequestParam("entId")Long entId);
    @GetMapping("/updateSubAlarm")
    void updateSubAlarm(@RequestParam("subAlarm")Boolean subAlarm, @RequestParam("deptId")Long deptId);

    @GetMapping("/getDeptParentLink")
    JsonResult<String> getDeptParentLink(@RequestParam("deptId") Long deptId);

    @GetMapping("/getDepartmentByDeptIdList")
    JsonResult<List<RemoteDepartmentDto>> getDepartmentByDeptIdList(@RequestBody GetDepartmentByDeptIdListReqDto reqDto);

    @PostMapping("/getListByDeptIds")
    JsonResult<List<RemoteDepartmentDto>> getListByDeptIds(@RequestBody RemoteDeptIdDto dto);

    @GetMapping("/getRootDepartment")
    JsonResult<RemoteDepartmentDto> getRootDepartment(@RequestParam("entId") Long entId);

    /**
     *查询当前部门的所有父级部门信息（包含自己）
     * @param deptId
     * @return
     */
    @GetMapping("/getAllParentDept")
    JsonResult<List<RemoteDepartmentDto>> getAllParentDept(@RequestParam("deptId") Long deptId);

    @GetMapping("/getChildrenDeptIdsByDeptId")
    JsonResult<List<Long>> getChildrenDeptIdsByDeptId(@RequestParam("deptId") Long deptId,@RequestParam("subFlag") Boolean subFlag,@RequestParam("selfFlag") Boolean selfFlag);

    @PostMapping("/getDepartmentListByUser")
    JsonResult<List<RemoteDepartmentDto>> getDepartmentListByUser(@RequestBody TokenUser tokenUser, @RequestParam(value = "deptId", required = false) Long deptId);

    @GetMapping("/getDeptIdsByEntId")
    JsonResult<List<Long>> getDeptIdsByEntId(@RequestParam(value = "entId")Long entId);
}
