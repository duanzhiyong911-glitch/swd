package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseEmployeeResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserEnterpriseSimpleDto;
import com.swd.ljdw.user.entity.dto.req.SupervisorQueryDto;
import com.swd.ljdw.user.entity.dto.req.employee.GetByDepartmentPageReqDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntSwitchDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeBriefResDto;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Enterprise;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;


/**
 * @author LSY
 * @since 2023/11/21
 */
@Mapper
public interface EmployeeDao extends BaseMapper<Employee> {

    Integer exist(Long employeeId);

    int insert(Employee employee);

    List<Employee> getNickNameById(@Param("list") List<Long> accountManagerIdList);

    void delete(Long employeeId);

    IPage<EmployeeBriefResDto> getByDepartmentPage(@Param("page") Page<Enterprise> page, @Param("param") GetByDepartmentPageReqDto reqDto);

    void update(@Param("empl") Employee employee, @Param("now") LocalDateTime now);

    Employee getByUserName(@Param("userName") String userName);

    List<Long> getEntIdByUserNameList(@Param("userNameList") List<String> userNameList);

    Employee getByUserId(@Param("employeeId")Long employeeId);

    void updateZoneAndLang(@Param("employeeId") long employeeId,@Param("timeZone") long timeZone,@Param("lang") String lang );
    List<Employee> getByEmployeeIdList(List<Long> employeeIdList);

    List<EmployeeBriefResDto> getEmployeeList(@Param("list") List<Long> deptIdList, @Param("queryStr") String queryStr);

    void updatePsw(@Param("employeeId") Long employeeId, @Param("password") String password, @Param("updateTime") LocalDateTime updateTime);

    List<Long> getEmployeeIdList(@Param("deptId") Long deptId);

    List<EmployeeBriefResDto> getExportEmployeeList(List<Long> idList);

    EmployeeBriefResDto getResDto(Long employeeId);

    String getDepartmentName(Long employeeId);

    void updateEnt(Employee employee);

    List<Employee> getByEntId(@Param("entId")Long entId);

    void updateStatus(EntSwitchDto switchDto);

    void updateInfo(Employee employee);

    Employee selectByEmployeeId(@Param("employeeId")Long employeeId);

    Employee get(@Param("employeeId")Long employeeId);

    List<Employee> getSupperAdminOfEnt(@Param("list") Set<Long> entIds);

    Integer superAdminCount(List<Long> employeeIdList);

    void deleteOfEnt(@Param("entId") Long entId);

    void updateSubAlarm(@Param("employeeId") Long employeeId, @Param("subAlarm") Boolean subAlarm, @Param("now") LocalDateTime now);

    /**
     * 判断用户是否拥有业务员角色
     *
     * @param name 账号
     * @return
     */
    int hasBusinessRole(@Param("name") String name);

    List<Long> listAllEmployeeId();
    
    List<RemoteEnterpriseEmployeeResDto> getAllEmployee(@Param("list")List<Long> entIdList);

    List<Long> getAllEmployeeId(@Param("list")List<Long> entIdList);

    List<RemoteUserEnterpriseSimpleDto> getUserEnterpriseByEntIds (@Param ("entIds") List<String> entIds, @Param ("entTypes") List<Integer> entTypes);

    List<RemoteUserEnterpriseSimpleDto> getUserEnterpriseByParentLink (@Param ("parentLink") String parentLink, @Param ("entTypes") List<Integer> entTypes);

    List<Employee> getEmpList(@Param("offset") int offset, @Param("pageSize") int pageSize);

    List<EmployeeBriefResDto> getSupervisorByEntId(@Param("parentLink") String parentLink, @Param("req") SupervisorQueryDto supervisorQueryDto);
}
