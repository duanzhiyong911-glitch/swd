package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.dto.mid.ObjectDto;
import com.swd.ljdw.user.entity.dto.res.GetDepartmentResDto;
import com.swd.ljdw.user.entity.dto.res.department.DeptBriefResDto;
import com.swd.ljdw.user.entity.po.Department;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author LSY
 * @since 2023/11/30
 */
@Mapper
public interface DepartmentDao {

    void insert(Department department);

    Department get(@Param("deptId")Long deptId);

    List<Department> getDepartmentByPage(@Param("offset")Integer offset,@Param("pageSize") Integer pageSize);

    void delete(Long deptId);

    List<Department> getAllDepartmentList(@Param("entId") Long entId);

    Integer update(Department department);

    String getParentLink(@Param("deptId") Long deptId);

    Department getLevelInfoById(Long deptId);

    List<Department> getAllSubLevelInfoList(String parentLink);

    void updateParentId(@Param("dept") Department department, @Param("updateTime") LocalDateTime now);

    void transfer(@Param("list") List<Department> departments, @Param("updateTime") LocalDateTime now);

    List<Long> exist(@Param("entId") Long entId, @Param("list") List<Long> deptIdList);

    /**
     * 根据组织id查询部门列表
     * @param entId 组织id
     * @return List<Department>
     */
    List<Department> getDepartmentList(@Param("entId") Long entId);
    List<Department> getDepartmentPage(@Param("entId") Long entId, @Param("offset")  Integer offset, @Param("pageSize")  Integer pageSize);

    List<DeptBriefResDto> getDeptList(@Param("list") List<Long> deptIdList, @Param("queryStr") String queryStr);

    Department getDepartmentByEmployeeId(@Param("employeeId") Long employeeId);

    List<Department> getAllSubBriefInfoList(@Param("parentLink") String parentLink);

    List<GetDepartmentResDto> getDepartment(@Param("deptIds") List<Long> deptIds, @Param("queryStr") String queryStr);

    void updateSubAlarm(@Param("subAlarm")Boolean subAlarm, @Param("deptId")Long deptId);

    List<Department> getList(@Param("deptIdList") List<Long> deptIdList);

    /**
     * 查询全部部门id列表
     * @return 部门id列表
     */
    List<Long> getAllDeptId();

    /**
     * 查询全部部门（包含部门id和父级id）
     * @return List<ObjectDto>
     */
    List<ObjectDto> getAllObjectDto();

    List<Department> getListByDeptIds(@Param("deptIds") List<Long> deptIds);

    /**
     * 获取直属下级部门
     * @param deptId 所属部门id
     * @return List<Department>
     */
    List<Department> getDirectSub(@Param("deptId") Long deptId);

    /**
     * 查询组织下的虚拟部门（顶级部门）
     * @param entId 所属组织id
     * @return Department
     */
    Department getVirtualDept(@Param("entId") Long entId);

    Integer hasSub(@Param("deptId") Long deptId);

    List<Department> getDeptIdByEntIdList(@Param("list") List<Long> entIdList);

    void deleteOfEnt(@Param("entId") Long entId);

    void updateRootDeptName(@Param("entId") Long entId, @Param("rootDeptName") String rootDeptName, @Param("updateTime") LocalDateTime updateTime);
}
