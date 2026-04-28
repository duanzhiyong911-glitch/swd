package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentEmployeeResDto;
import com.swd.ljdw.user.entity.dto.res.department.GetDeptManagementResDto;
import com.swd.ljdw.user.entity.dto.res.department.StatisticResDto;
import com.swd.ljdw.user.entity.po.Department;
import com.swd.ljdw.user.entity.po.DepartmentEmployee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author LSY
 * @since 2023/11/30
 */
@Mapper
public interface DepartmentEmployeeDao {
    void clearAll(Long deptId);

    List<StatisticResDto> statisticByDeptIdList(@Param("list") List<Department> deptIdList);

    void insert(DepartmentEmployee departmentEmployee);

    void insertBatch(List<DepartmentEmployee> departmentEmployeeList);

    void deleteByEmployeeId(Long employeeId);

    void quit(@Param("list") List<Long> employeeIdList);

    void quitDept(@Param("deptId") Long deptId, @Param("list") List<Long> employeeIdList);

    List<GetDeptManagementResDto> statisticByDepartment(@Param("deptIdList") List<Long> deptIdList);

    Boolean hasEmployee(Long deptId);

    void update(@Param("departmentEmployee") DepartmentEmployee departmentEmployee, @Param("now") LocalDateTime now);

    @Select("select dept_id from t_department_employee where employee_id=#{userId}")
    long getDeptIdByUserId(@Param("userId") Long userId);

    Long getDeptIdByEmployeeId(Long employeeId);

    /**
     * 根据成员id查找部门
     * @param employeeId 成员id
     * @return List<DepartmentEmployee>
     */
    DepartmentEmployee queryByEmployee(@Param("employeeId") Long employeeId);

    void transfer(@Param("deptId") Long deptId, @Param("list") List<Long> employeeIdList, @Param("now") LocalDateTime now);

    List<RemoteDepartmentEmployeeResDto> getAllEmployee(@Param("list") List<Long> deptIdList);
}
