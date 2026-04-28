package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.pojo.user.department.GetDepartmentByDeptIdListReqDto;
import com.swd.ljdw.api.pojo.user.department.GetDeptIdListReqDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDeptIdDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.DepartmentConvertor;
import com.swd.ljdw.user.entity.dto.req.department.CreateReqDto;
import com.swd.ljdw.user.entity.dto.req.department.DeleteReqDto;
import com.swd.ljdw.user.entity.dto.res.department.*;
import com.swd.ljdw.user.entity.po.Department;
import com.swd.ljdw.user.service.DepartmentService;
import com.swd.ljdw.user.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/29
 */
@Slf4j
@Api("部门管理")
@RestController
@RequestMapping(RemoteDepartmentService.PATH)
public class DepartmentController extends AbstractController implements RemoteDepartmentService {
    @Autowired
    private DepartmentService departmentService;

    @ApiOperation("部门简要信息树层级")
    @GetMapping("/getDeptBriefTree")
    public JsonResult<DeptBriefTreeResDto> getDeptBriefTree() {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(departmentService.getDeptBriefTree(user));
    }

    @ApiOperation("新增部门")
    @OperationLog(module = BusinessType.DEPARTMENT_MANAGEMENT, action = OperationType.INSERT)
    @PostMapping("/create")
    public JsonResult<Void> create(@RequestBody CreateReqDto reqDto) {
        Assert.notNull(reqDto.getParentId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getDeptName(), DetailedErrorType.PARAM_IS_NULL);
        TokenUser user = getTokenUser();
        departmentService.create(user, reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("部门管理树")
    @PostMapping("/getDeptManagement")
    @Deprecated
    public JsonResult<GetDeptManagementResDto> getDeptManagement() {
        return JsonResponseUtil.succ(departmentService.getDeptManagement(getTokenUser()));
    }

    @ApiOperation("删除部门")
    @OperationLog(module = BusinessType.DEPARTMENT_MANAGEMENT, action = OperationType.DELETE)
    @PostMapping("/delete")
    public JsonResult<Void> delete(@RequestBody DeleteReqDto reqDto) {
        Assert.notNull(reqDto.getDeptId(), DetailedErrorType.PARAM_IS_NULL);
        TokenUser user = getTokenUser();
        departmentService.delete(user, reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("查询所有下级部门统计信息列表")
    @GetMapping("/getAllSubStatisticInfoList")
    public JsonResult<StatisticResDto> getAllSubStatisticInfoList() {
        return JsonResponseUtil.succ(departmentService.getAllSubStatisticInfoList(getTokenUser()));
    }

    @ApiOperation("查询部门信息")
    @ApiImplicitParam(name = "deptId", value = "部门id")
    @GetMapping("/get")
    public JsonResult<BriefResDto> get(Long deptId) {
        return JsonResponseUtil.succ(departmentService.get(deptId));
    }

    @ApiOperation("查询部门列表")
    @ApiImplicitParam(name = "queryStr", value = "查询字符串")
    @GetMapping("/getDeptList")
    public JsonResult<List<DeptBriefResDto>> getDeptList(@RequestParam(value = "queryStr", required = false) String queryStr) {
        return JsonResponseUtil.succ(departmentService.getDeptList(getTokenUser(), queryStr));
    }

    @ApiOperation("编辑部门")
    @OperationLog(module = BusinessType.DEPARTMENT_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/update")
    public JsonResult<Void> update(@RequestBody UpdateReqDto reqDto) {
        Assert.notNull(reqDto.getDeptId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getDeptName(), DetailedErrorType.PARAM_IS_NULL);
        TokenUser user = getTokenUser();
        departmentService.update(user, reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("转移部门")
    @OperationLog(module = BusinessType.DEPARTMENT_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/transfer")
    public JsonResult<Void> transfer(@RequestBody TransferReqDto reqDto) {
        Assert.notNull(reqDto.getDeptId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getNewParentId(), DetailedErrorType.PARAM_IS_NULL);
        departmentService.transfer(reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("部门树接口(包含对应设备数量)")
    @GetMapping("/getDepartmentTree")
    public JsonResult<DepartmentTreeResDto> getDepartmentTree() {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(departmentService.getDepartmentTree(tokenUser));
    }

    @ApiOperation("部门列表接口")
    @GetMapping("/getDepartmentList")
    public JsonResult<List<DeptBriefResDto>> getDepartmentList() {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(departmentService.getDepartmentList(tokenUser));
    }

    @Override
    public JsonResult<List<Long>> getDeptIdListByUser(GetDeptIdListReqDto getDeptIdListReqDto) {
        return JsonResponseUtil.succ(departmentService.getDeptIdListByUser(getDeptIdListReqDto));
    }

    @Override
    public JsonResult<List<Long>> getDeptIdListByRole(Long employeeId, Long deptId, Long entId) {
        return JsonResponseUtil.succ(departmentService.getDeptIdListByRole(employeeId, deptId, entId));
    }

    @Override
    public JsonResult<List<Long>> getDeptIdListByDeptId(long deptId) {
        return JsonResponseUtil.succ(departmentService.getDeptIdListByDeptId(deptId));
    }

    @Override
    public JsonResult<RemoteDepartmentDto> getDepartment(Long deptId) {
        return JsonResponseUtil.succ(departmentService.getDepartment(deptId));
    }

    @Override
    public JsonResult<List<RemoteDepartmentDto>> getDepartmentByPage(Integer pageIndex, Integer pageSize) {
        return JsonResponseUtil.succ(departmentService.getDepartmentByPage(pageIndex, pageSize));
    }


    @Override
    public JsonResult<Long> getDeptIdByEmployeeId(Long employeeId) {
        return JsonResponseUtil.succ(departmentService.getDeptIdByEmployeeId(employeeId));
    }

    @Override
    public JsonResult<List<RemoteDepartmentDto>> getDeptListByUser(Long employeeId) {
        return JsonResponseUtil.succ(departmentService.getDeptListByUser(employeeId));
    }

    @Override
    @GetMapping("/getDeptBrief")
    public RemoteDepartmentDto getDeptBrief(Long entId) {
        Department department = departmentService.getDeptBrief(entId);
        return BeanUtil.copyToEntity(department, RemoteDepartmentDto.class);
    }

    @Override
    @GetMapping("/updateSubAlarm")
    public void updateSubAlarm(Boolean subAlarm, Long deptId) {
        departmentService.updateSubAlarm(subAlarm, deptId);
    }

    @Override
    @PostMapping("/getListByDeptIds")
    public JsonResult<List<RemoteDepartmentDto>> getListByDeptIds(@RequestBody RemoteDeptIdDto dto) {
        List<Department> list = departmentService.getListByDeptIds(dto.getDeptIds());
        return JsonResponseUtil.succ(DepartmentConvertor.INSTANCE.toRemoteDepartmentDtoList(list));
    }

    @Override
    public JsonResult<String> getDeptParentLink(Long deptId) {
        return JsonResponseUtil.succ(departmentService.getDeptParentLink(deptId));
    }

    @Override
    public JsonResult<List<RemoteDepartmentDto>> getDepartmentByDeptIdList(GetDepartmentByDeptIdListReqDto reqDto) {
        return JsonResponseUtil.succ(DepartmentConvertor.INSTANCE.toRemoteDepartmentDtoList(departmentService.getDepartmentByDeptIdList(reqDto.getDeptIdList())));
    }

    @Override
    public JsonResult<RemoteDepartmentDto> getRootDepartment(Long entId) {
        return JsonResponseUtil.succ(departmentService.getRootDepartment(entId));
    }

    @Override
    public JsonResult<List<RemoteDepartmentDto>> getAllParentDept(Long deptId) {
        return JsonResponseUtil.succ(DepartmentConvertor.INSTANCE.toRemoteDepartmentDtoList(departmentService.getAllParentDept(deptId)));
    }

    @Override
    public JsonResult<List<Long>> getChildrenDeptIdsByDeptId(Long deptId, Boolean subFlag, Boolean selfFlag) {
        return JsonResponseUtil.succ(departmentService.queryChildrenIdList(deptId, subFlag, selfFlag));
    }

    @Override
    public JsonResult<List<RemoteDepartmentDto>> getDepartmentListByUser(TokenUser tokenUser, Long deptId) {
        return JsonResponseUtil.succ(DepartmentConvertor.INSTANCE.toRemoteDepartmentDtoList(departmentService.getDepartmentListByUser(deptId, tokenUser)));
    }

    @Override
    public JsonResult<List<Long>> getDeptIdsByEntId(Long entId) {
        return JsonResponseUtil.succ(departmentService.getDeptIdsByEntId(entId));
    }

    @ApiOperation("获取指定部门设备数")
    @ApiImplicitParam(value = "部门id(不传时默认当前用户能看到的最顶级节点)", name = "deptId")
    @GetMapping("/getDeviceCount")
    public JsonResult<DepartmentTreeResDto> getDeviceCount(Long deptId) {
        return JsonResponseUtil.succ(departmentService.getDepartmentTree(getTokenUser(), deptId));
    }
}
