package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentEmployeeResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseEmployeeResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.EasyExcelUtils;
import com.swd.ljdw.commons.util.MD5PasswordUtil;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.user.convertor.DepartmentConvertor;
import com.swd.ljdw.user.convertor.DepartmentEmployeeConvertor;
import com.swd.ljdw.user.convertor.EmployeeConvertor;
import com.swd.ljdw.user.entity.dto.req.SupervisorQueryDto;
import com.swd.ljdw.user.entity.dto.req.employee.*;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntSwitchDto;
import com.swd.ljdw.user.entity.dto.res.department.BriefResDto;
import com.swd.ljdw.user.entity.dto.res.department.StatisticResDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeBriefResDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeInfoResDto;
import com.swd.ljdw.user.entity.po.DepartmentEmployee;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.po.UserRole;
import com.swd.ljdw.user.entity.vo.RoleVo;
import com.swd.ljdw.user.mapper.core.DepartmentEmployeeDao;
import com.swd.ljdw.user.mapper.core.EmployeeDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {
    @Autowired
    private EmployeeDao employeeDao;
    @Autowired
    private DepartmentEmployeeDao departmentEmployeeDao;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private UserRoleService userRoleService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private UserService userService;

    private static final Integer EXPORT_BATCH_SIZE = 500;
    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public boolean exist(Long employeeId) {
        return Objects.nonNull(employeeDao.exist(employeeId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(TokenUser user, CreateReqDto reqDto) {
        // TODO 校验权限

        Long entId = user.getEntId();
        Long deptId = reqDto.getDeptId();
        Long roleId = reqDto.getRoleId();
        if (!departmentService.allExist(entId, Collections.singletonList(deptId))) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<RoleVo> roleList = roleService.getRoleList(null, user.getRoleId());
        List<Long> roleIdList = roleList.stream()
                .filter(role -> !RoleConstant.RoleType.SUPER_ADMIN.isMatch(role.getType()))
                .map(RoleVo::getRoleId)
                .collect(Collectors.toList());
        if (!roleIdList.contains(roleId)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        Employee employee = EmployeeConvertor.INSTANCE.fromEmployeeCreateReqDto(reqDto);
        employee.setEntId(entId);
        employee.createNow();

        DepartmentEmployee departmentEmployee = new DepartmentEmployee();
        departmentEmployee.setDeptId(deptId);
        departmentEmployee.setEmployeeId(employee.getEmployeeId());
        departmentEmployee.createNow();

        UserRole userRole = new UserRole();
        userRole.setId(SnowFlakeComponent.getInstance().nextId());
        userRole.setUserId(employee.getEmployeeId());
        userRole.setRoleId(roleId);

        try {
            employeeDao.insert(employee);
        } catch (DuplicateKeyException e) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
        departmentEmployeeDao.insert(departmentEmployee);
        userRoleService.insert(userRole);
    }

    @Override
    public void insert(Employee employee) {
        employeeDao.insert(employee);
    }

    @Override
    public Employee selectByEmployeeId(Long accountManagerId) {
        return employeeDao.selectByEmployeeId(accountManagerId);
    }

    @Override
    public void create(Employee employee) {
        employeeDao.insert(employee);
    }

    @Override
    public Map<Long, String> getNickNameById(List<Long> employeeIdList) {
        if (CollectionUtils.isEmpty(employeeIdList)) {
            return Collections.emptyMap();
        }
        List<Employee> employeeList = employeeDao.getNickNameById(employeeIdList);
        return employeeList.stream()
                .collect(Collectors.toMap(Employee::getEmployeeId,
                                        Employee::getNickName,
                                        (oldVal, newVal) -> oldVal));
    }

    @Override
    public List<StatisticResDto> statisticByDeptIdList(List<Long> deptIdList) {
        return DepartmentConvertor.INSTANCE.getDeptManagementPageResDtoListToStatisticResDtoList(departmentEmployeeDao.statisticByDepartment(deptIdList));
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(TokenUser user, Long employeeId) {
        // TODO 操作权限校验

        if (isSuperAdmin(employeeId)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        employeeDao.delete(employeeId);
        departmentEmployeeDao.deleteByEmployeeId(employeeId);
        userRoleService.deleteByUserId(employeeId);
    }

    private boolean isSuperAdmin(Long employeeId) {
        return hasSuperAdmin(Collections.singletonList(employeeId));
    }

    @Override
    public IPage<EmployeeBriefResDto> getByDepartmentPage(TokenUser user, GetByDepartmentPageReqDto reqDto) {
        // TODO 操作权限校验

        Page<Enterprise> page = Page.of(reqDto.getPageIndex(), reqDto.getPageSize());
        return employeeDao.getByDepartmentPage(page, reqDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TokenUser user, UpdateReqDto reqDto) {
        // TODO 操作权限校验

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        Long deptId = reqDto.getDeptId();
        if (Objects.nonNull(deptId)) {
            if (!departmentService.allExist(user.getEntId(), Collections.singletonList(deptId))) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            DepartmentEmployee departmentEmployee = DepartmentEmployeeConvertor.INSTANCE.fromUpdateReqDto(reqDto);
            departmentEmployeeDao.update(departmentEmployee, now);
        }

        Long roleId = reqDto.getRoleId();
        if (Objects.nonNull(roleId)) {
            List<RoleVo> roleList = roleService.getRoleList(null, user.getRoleId());
            List<Long> roleIdList = roleList.stream()
                    .filter(role -> !RoleConstant.RoleType.SUPER_ADMIN.isMatch(role.getType()))
                    .map(RoleVo::getRoleId)
                    .collect(Collectors.toList());
            if (!roleIdList.contains(roleId)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            userRoleService.update(roleId, reqDto.getEmployeeId());
        }

        if (Objects.nonNull(reqDto.getNickName())) {
            Employee employee = EmployeeConvertor.INSTANCE.fromUpdateReqDto(reqDto);
            employeeDao.update(employee, now);
        }
    }

    @Override
    public void quit(QuitReqDto reqDto) {
        // TODO 操作权限校验

        departmentEmployeeDao.quitDept(reqDto.getDeptId(), reqDto.getEmployeeIdList());
    }

    @Override
    public void join(JoinReqDto reqDto) {
        // TODO 操作权限校验

        List<Long> employeeIdList = reqDto.getEmployeeIdList();
        List<Employee> employeeList = employeeDao.getByEmployeeIdList(employeeIdList);
        if (employeeIdList.size() != employeeList.size()) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long entId = getSameEntId(employeeList);

        Long deptId = reqDto.getDeptId();
        if (!departmentService.allExist(entId, Collections.singletonList(deptId))) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        List<DepartmentEmployee> departmentEmployeeList = new ArrayList<>(employeeIdList.size());
        for (Long employeeId : employeeIdList) {
            DepartmentEmployee departmentEmployee = new DepartmentEmployee();
            departmentEmployee.setEmployeeId(employeeId);
            departmentEmployee.setDeptId(deptId);
            departmentEmployee.createNow();
            departmentEmployeeList.add(departmentEmployee);
        }
        departmentEmployeeDao.insertBatch(departmentEmployeeList);
    }

    @Override
    public List<EmployeeBriefResDto> getEmployeeList(TokenUser user, String queryStr) {
        DataPermissions dataPermissions = userService.getDataPermissions(user, true);
        boolean present = Optional.ofNullable(dataPermissions)
                .map(DataPermissions::getDeptIds)
                .isPresent();
        if (!present) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return employeeDao.getEmployeeList(dataPermissions.getDeptIds(), queryStr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(TokenUser user, TransferReqDto reqDto) {
        // TODO 权限校验

        List<Long> employeeIdList = reqDto.getEmployeeIdList();
        List<Employee> employeeList = employeeDao.getByEmployeeIdList(employeeIdList);
        if (employeeIdList.size() != employeeList.size()) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (hasSuperAdmin(employeeIdList)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        Long entId = getSameEntId(employeeList);

        if (!Objects.equals(entId, user.getEntId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }

        Long deptId = reqDto.getDeptId();
        if (!departmentService.allExist(entId, Collections.singletonList(deptId))) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        departmentEmployeeDao.transfer(reqDto.getDeptId(), reqDto.getEmployeeIdList(), LocalDateTime.now(ZoneOffset.UTC));
    }

    private boolean hasSuperAdmin(List<Long> employeeIdList) {
        Integer count = employeeDao.superAdminCount(employeeIdList);
        return Objects.nonNull(count) && count > 0;
    }

    @Override
    public String resetPsw(TokenUser user, Long employeeId) {
        String newPassword = UUID.randomUUID().toString(true).substring(0, 6);
        updatePsw(user, employeeId, MD5PasswordUtil.MD5(newPassword));
        return newPassword;
    }

    @Override
    public void updatePsw(TokenUser user, Long employeeId, String password) {
        if (Objects.isNull(employeeId)) {
            employeeId = user.getUserId();
        } else {
            // TODO 权限校验
        }

        updatePsw(employeeId, password);
    }


    @Override
    public void updatePsw(Long employeeId, String password) {
        employeeDao.updatePsw(employeeId, password, LocalDateTime.now(ZoneOffset.UTC));
        // TODO token失效

    }

    @Override
    public Employee get(Long employeeId) {
        return employeeDao.get(employeeId);
    }

    @Override
    public void updateZoneAndLang(Long employeeId, Integer timeZoneSecond, String lang) {
        employeeDao.updateZoneAndLang(employeeId, timeZoneSecond, lang);
    }

    @Override
    public List<Employee> getSupperAdminOfEnt(Set<Long> entIds) {
        if (!CollectionUtils.isEmpty(entIds) && entIds.size() > BatchLimitConstant.MAX_COUNT_1000) {
            List<Employee> supperAdminOfEnt = Lists.newArrayList();
            // 分批次查询
            List<Long> entIdsList = new ArrayList<>(entIds);
            List<List<Long>> entIdListPar = ListUtil.split(entIdsList, BatchLimitConstant.MAX_COUNT_1000);
            for (List<Long> entIdList : entIdListPar) {
                Set<Long> entIdSet = new HashSet<>(entIdList);
                List<Employee> temp = employeeDao.getSupperAdminOfEnt(entIdSet);
                if (!CollectionUtils.isEmpty(temp)) supperAdminOfEnt.addAll(temp);
            }
            return supperAdminOfEnt;
        }
        return employeeDao.getSupperAdminOfEnt(entIds);
    }

    @Override
    public List<Employee> getByIds(List<Long> idList) {
        return employeeDao.getByEmployeeIdList(idList);
    }

    @Override
    public Employee getSupperAdminOfEnt(Long entId) {
        // 不用修改，单个参数
        List<Employee> supperAdminList = getSupperAdminOfEnt(Collections.singleton(entId));
        return CollectionUtils.firstElement(supperAdminList);
    }

    @Override
    public void deleteOfEnt(Long entId) {
        List<Long> employeeIdList = getByEntId(entId).stream()
                .map(Employee::getEmployeeId)
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(employeeIdList)) {
            departmentEmployeeDao.quit(employeeIdList);
            employeeDao.deleteOfEnt(entId);
        }
    }

    @Override
    public List<RemoteEnterpriseEmployeeResDto> getAllEmployee(List<Long> entIdList) {
        return employeeDao.getAllEmployee(entIdList);
    }

    @Override
    public List<Long> getAllEmployeeId(List<Long> entIdList) {
        return employeeDao.getAllEmployeeId(entIdList);
    }

    /**
     * 根据企业ID获取所有员工列表。(特别说明：只查询成员Id、用户名和企业Id，有其它字段查询的需求请自行补充)
     * @param entId 企业ID
     * @return 员工列表
     */
    @Override
    public List<Employee> getAllEmployee(Long entId) {
        if (entId == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        LambdaQueryWrapper<Employee> employeeQuery = new LambdaQueryWrapper<>();
        employeeQuery
                .eq(Employee::getEntId, entId)
                .select(Employee::getEmployeeId, Employee::getUserName, Employee::getEntId);

        return employeeDao.selectList(employeeQuery);
    }

    @Override
    public void exportDepartmentEmployee(TokenUser user, Long deptId, HttpServletResponse response) {
        // TODO 操作权限校验

        List<Long> employeeIdList = employeeDao.getEmployeeIdList(deptId);

        ServletOutputStream outputStream;
        try {
            EasyExcelUtils.prepareExcelResponse(response);
            outputStream = response.getOutputStream();
        } catch (IOException e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }

        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(outputStream)
                    .head(excelHeaderBuilderService.getDepartmentEmployeeHeaders(user))
                    // .registerConverter(LocalDateTimeConvertor.INSTANCE)
                    .build();
            WriteSheet writeSheet = EasyExcel.writerSheet().build();
            for (List<Long> idList : ListUtil.partition(employeeIdList, EXPORT_BATCH_SIZE)) {
                List<EmployeeBriefResDto> exportEmployeeList = employeeDao.getExportEmployeeList(idList);
                exportEmployeeList.forEach(employee -> {
                    if (Objects.nonNull(employee.getCreateTime())) {
                        employee.setCreateTime(DateTimeUtil.convertUtc0ToLocalTime(employee.getCreateTime(), user.getTimeZone()));
                    }
                });
                excelWriter.write(exportEmployeeList, writeSheet);
            }
        } finally {
            if (Objects.nonNull(excelWriter)) {
                excelWriter.finish();
            }
        }
    }

    @Override
    public EmployeeInfoResDto get(TokenUser user, Long employeeId) {
        // TODO 操作权限校验

        EmployeeBriefResDto employeeResDto = employeeDao.getResDto(employeeId);

        // 处理翻译
        if (Objects.nonNull(employeeResDto.getRoleNameTranscode())) {
            List<Integer> list = Arrays.asList(employeeResDto.getRoleNameTranscode());
            Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.OTHER.getType(), list, user.getLang());
            String RoleName = translateMap.get(employeeResDto.getRoleNameTranscode());
            if (StringUtil.isNotBlank(RoleName)){
                employeeResDto.setRoleName(RoleName);
            }
        }

        DepartmentEmployee departmentEmployee = departmentEmployeeDao.queryByEmployee(employeeId);
        if (Objects.isNull(departmentEmployee)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        BriefResDto briefResDto = departmentService.get(departmentEmployee.getDeptId());
        if (Objects.isNull(briefResDto)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return new EmployeeInfoResDto(employeeResDto, briefResDto);
    }

    @Override
    public void updateEnt(Employee employee) {
        employeeDao.updateEnt(employee);
    }

    @Override
    public List<Employee> getByEntId(Long entId) {
        return employeeDao.getByEntId(entId);
    }

    @Override
    public void updateStatus(EntSwitchDto switchDto) {
        employeeDao.updateStatus(switchDto);
    }

    @Override
    public void updateInfo(Employee employee) {
        employeeDao.updateInfo(employee);
    }

    private static Long getSameEntId(List<Employee> employeeList) {
        List<Long> entIdList = employeeList.stream()
                .map(Employee::getEntId)
                .distinct()
                .collect(Collectors.toList());
        if (!CollectionUtils.hasUniqueObject(entIdList)) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        return CollectionUtils.firstElement(entIdList);
    }

    @Override
    public Employee getByUserName(String userName) {
        return employeeDao.getByUserName(userName);
    }

    @Override
    public List<Long> getEntIdByUserNameList(List<String> userNameList) {
        if (CollectionUtils.isEmpty(userNameList)) {
            return new ArrayList<>();
        }
        return employeeDao.getEntIdByUserNameList(userNameList);
    }

    @Override
    public void updateSubAlarm(Long employeeId, Boolean subAlarm) {
        employeeDao.updateSubAlarm(employeeId, subAlarm, LocalDateTime.now(ZoneOffset.UTC));
    }

    @Override
    public List<Long> listAllEmployeeId() {
        return employeeDao.listAllEmployeeId();
    }
    
    @Override
    public List<RemoteDepartmentEmployeeResDto> getAllEmployeeByDept(List<Long> deptIdList) {
        return departmentEmployeeDao.getAllEmployee(deptIdList);
    }

    @Override
    public List<Employee> getEmpList(int pageIndex, int pageSize) {
        return employeeDao.getEmpList((pageIndex - 1) * pageSize, pageSize);
    }

    @Override
    public List<EmployeeBriefResDto> getSupervisorByEntId(String parentLink, SupervisorQueryDto supervisorQueryDto) {
        return employeeDao.getSupervisorByEntId(parentLink, supervisorQueryDto);
    }
}
