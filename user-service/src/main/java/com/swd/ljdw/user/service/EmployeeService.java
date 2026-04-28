package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentEmployeeResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseEmployeeResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.req.SupervisorQueryDto;
import com.swd.ljdw.user.entity.dto.req.employee.*;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntSwitchDto;
import com.swd.ljdw.user.entity.dto.res.department.StatisticResDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeBriefResDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeInfoResDto;
import com.swd.ljdw.user.entity.po.Employee;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author LSY
 * @since 2023/11/21
 */
public interface EmployeeService {
    boolean exist(Long accountManagerId);

    void create(TokenUser user, CreateReqDto reqDto);
    void create(Employee employee);

    Map<Long, String> getNickNameById(List<Long> accountManagerIdList);

    List<StatisticResDto> statisticByDeptIdList(List<Long> deptIdList);

    void delete(TokenUser user, Long employeeId);

    IPage<EmployeeBriefResDto> getByDepartmentPage(TokenUser user, GetByDepartmentPageReqDto reqDto);

    void update(TokenUser user, UpdateReqDto reqDto);

    void quit(QuitReqDto reqDto);

    void join(JoinReqDto reqDto);

    List<EmployeeBriefResDto> getEmployeeList(TokenUser user, String queryStr);

    void transfer(TokenUser user, TransferReqDto reqDto);

    String resetPsw(TokenUser user, Long employeeId);

    void updatePsw(TokenUser user, Long employeeId, String password);

    void exportDepartmentEmployee(TokenUser user, Long deptId, HttpServletResponse response);

    EmployeeInfoResDto get(TokenUser user, Long employeeId);

    void updateEnt(Employee employee);

    List<Employee> getByEntId(Long entId);

    void updateStatus(EntSwitchDto switchDto);

    void updateInfo(Employee employee);

    void insert(Employee employee);

    Employee selectByEmployeeId(Long accountManagerId);

    void updatePsw(Long employeeId, String password);

    Employee get(Long employeeId);

    void updateZoneAndLang(Long employeeId, Integer timeZoneSecond, String lang);

    /**
     * 从这里开始找，优化长in
     * @param entIds
     * @return
     */
    List<Employee> getSupperAdminOfEnt(Set<Long> entIds);

    List<Employee> getByIds(List<Long> idList);

    Employee getSupperAdminOfEnt(Long entId);

    void deleteOfEnt(Long entId);

    List<RemoteEnterpriseEmployeeResDto> getAllEmployee(List<Long> entIdList);

    List<Long> getAllEmployeeId(List<Long> entIdList);


    /**
     * 获取企业下所有员工
     * @return
     */
    List<Employee> getAllEmployee(Long entId);

    Employee getByUserName(String userName);

    List<Long> getEntIdByUserNameList(List<String> userNameList);

    void updateSubAlarm(Long userId, Boolean subAlarm);

    List<Long> listAllEmployeeId();
    
    List<RemoteDepartmentEmployeeResDto> getAllEmployeeByDept(List<Long> longs);

    List<Employee> getEmpList(int pageIndex, int pageSize);

    List<EmployeeBriefResDto> getSupervisorByEntId(String parentLink, SupervisorQueryDto supervisorQueryDto);
}
