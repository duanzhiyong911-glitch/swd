package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.user.department.GetDeptIdListReqDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.mid.ObjectDto;
import com.swd.ljdw.user.entity.dto.req.department.CreateReqDto;
import com.swd.ljdw.user.entity.dto.req.department.DeleteReqDto;
import com.swd.ljdw.user.entity.dto.res.GetDepartmentResDto;
import com.swd.ljdw.user.entity.dto.res.department.*;
import com.swd.ljdw.user.entity.po.Department;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/30
 */
public interface DepartmentService {
    void create(TokenUser user, CreateReqDto reqDto);

    void delete(TokenUser user, DeleteReqDto reqDto);

    BriefResDto get(Long deptId);

    StatisticResDto getAllSubStatisticInfoList(TokenUser tokenUser);

    void update(TokenUser user, UpdateReqDto reqDto);

    void transfer(TransferReqDto reqDto);

    boolean allExist(Long entId, List<Long> deptIdList);

    DeptBriefTreeResDto getDeptBriefTree(TokenUser user);

    List<Department> getDepartmentListByUser(Long deptId, TokenUser user);

    GetDeptManagementResDto getDeptManagement(TokenUser user);

    List<DeptBriefResDto> getDeptList(TokenUser user, String queryStr);

    DepartmentTreeResDto getDepartmentTree(TokenUser tokenUser);

    List<GetDepartmentResDto> getDepartment(TokenUser tokenUser, String queryStr);

    List<Long> getDeptIdListByUser(GetDeptIdListReqDto getDeptIdListReqDto);

    /**
     * 根据角色查询包含下级部门列表
     * @param employeeId 用户id
     * @param deptId 所属部门
     * @param entId 组织id
     * @return 部门id列表
     */
    List<Long> getDeptIdListByRole(Long employeeId, Long deptId, Long entId);

    List<Long> getDeptIdListByDeptId(long deptId);

    RemoteDepartmentDto getDepartment(Long deptId);

    List<RemoteDepartmentDto> getDepartmentByPage(Integer pageIndex, Integer pageSize);

    Long getDeptIdByEmployeeId(Long employeeId);

    List<RemoteDepartmentDto> getDeptListByUser(Long employeeId);

    List<DeptBriefResDto> getDepartmentList(TokenUser tokenUser);

    Department getDeptBrief(Long deptId);

    void updateSubAlarm(Boolean subAlarm, Long deptId);

    String getDeptParentLink(Long deptId);

    List<Department> getDepartmentByDeptIdList(List<Long> deptIdList);

    /**
     * 查询全部部门id
     * @return 部门id列表
     */
    List<Long> getAllDeptId();

    /**
     * 查询全部部门（包含部门id和父级id）
     * @return List<ObjectDto>
     */
    List<ObjectDto> getAllObjectDto();

    List<Department> getListByDeptIds(List<Long> deptIds);

    /**
     * 查询所有下级部门
     *
     * @param deptId   当前所属部门id
     * @param subFlag  true:全部下级 false:直属下级
     * @param selfFlag 是否包含所属部门
     * @return 部门id列表
     */
    List<Long> queryChildrenIdList(Long deptId, Boolean subFlag, Boolean selfFlag);

    /**
     * 查询组织下的虚拟部门（顶级部门）
     * @param entId 所属组织id
     * @return Department
     */
    Department getVirtualDept(Long entId);

    void insert(Department department);

    void refreshDeptCache(List<Long> entIdList);

    RemoteDepartmentDto getRootDepartment(Long entId);

    void deleteOfEnt(Long entId);

    List<Department> getAllParentDept(Long deptId);

    DepartmentTreeResDto getDepartmentTree(TokenUser tokenUser, Long deptId);

    void updateRootDeptName(Long entId, String rootDeptName);

    List<Long> getDeptIdsByEntId(Long entId);
}
