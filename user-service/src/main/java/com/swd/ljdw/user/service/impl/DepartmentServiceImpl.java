package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.user.department.GetDeptIdListReqDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.commons.constant.DepartmentConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.convertor.DepartmentConvertor;
import com.swd.ljdw.user.entity.dto.mid.ObjectDto;
import com.swd.ljdw.user.entity.dto.req.department.CreateReqDto;
import com.swd.ljdw.user.entity.dto.req.department.DeleteReqDto;
import com.swd.ljdw.user.entity.dto.res.GetDepartmentResDto;
import com.swd.ljdw.user.entity.dto.res.department.*;
import com.swd.ljdw.user.entity.po.Department;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.DepartmentDao;
import com.swd.ljdw.user.mapper.core.DepartmentEmployeeDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.user.util.BeanUtil;
import com.swd.ljdw.user.util.StringUtil;
import org.apache.commons.collections4.map.MultiValueMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/11/30
 */
@Service
public class DepartmentServiceImpl implements DepartmentService {
    @Autowired
    private DepartmentDao departmentDao;
    @Autowired
    private DepartmentEmployeeDao departmentEmployeeDao;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private CarService carService;
    @Autowired
    private UserService userService;
    @Autowired
    private RedisService redisService;

    /** 转移批量更新批次大小 */
    private static final int TRANSFER_BATCH_SIZE = 100;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(TokenUser user, CreateReqDto reqDto) {
        // TODO 校验权限

        Department parent = departmentDao.get(reqDto.getParentId());
        if (Objects.isNull(parent)
                || !Objects.equals(parent.getEntId(), user.getEntId())) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Department department = DepartmentConvertor.INSTANCE.fromCreateReqDto(reqDto);
        department.setEntId(user.getEntId());
        department.createNow();
        department.setParent(parent);

        insert(department);
        /*
        List<String> parentDeptKeys = StringUtil.getLongListByPoint(department.getParentLink()).stream()
                .filter(id -> !Objects.equals(id, department.getDeptId()))
                .map(RedisConstant::getDeptAllDeptKey)
                .collect(Collectors.toList());
        String deptIdStr = Objects.toString(department.getDeptId());

        redisService.addToSet(RedisConstant.getEntDeptIdsKey(department.getEntId()), Objects.toString(department.getDeptId()));
        redisService.addToSet(RedisConstant.getDeptSubDeptKey(department.getParentId()), Objects.toString(department.getDeptId()));
        redisService.sAddPipeline(parentDeptKeys, deptIdStr);
        */
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(TokenUser user, DeleteReqDto reqDto) {
        // TODO 校验权限

        Long deptId = reqDto.getDeptId();
        Department department = departmentDao.get(deptId);
        if (Objects.isNull(department)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (Objects.equals(DepartmentConstant.ROOT_PARENT_ID, department.getParentId())) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        if (departmentDao.hasSub(deptId) > 0){
            throw new BaseException(ErrorTranslateCode.SUB_WITHIN_THE_DEPARTMENT);
        }
        if (hasEmployee(deptId)) {
            throw new BaseException(ErrorTranslateCode.MEMBERS_WITHIN_THE_DEPARTMENT);
        }
        if (hasDevice(deptId)) {
            throw new BaseException(ErrorTranslateCode.DEVICES_WITHIN_THE_DEPARTMENT);
        }

        departmentDao.delete(deptId);
        /*
        List<String> parentDeptKeys = StringUtil.getLongListByPoint(department.getParentLink()).stream()
                .filter(id -> !Objects.equals(id, department.getDeptId()))
                .map(RedisConstant::getDeptAllDeptKey)
                .collect(Collectors.toList());
        String deptIdStr = Objects.toString(department.getDeptId());

        redisService.delToSet(RedisConstant.getEntDeptIdsKey(department.getEntId()), deptIdStr);
        redisService.delToSet(RedisConstant.getDeptSubDeptKey(department.getParentId()), deptIdStr);
        redisService.sRemovePipeline(parentDeptKeys, deptIdStr);
        */
    }

    private boolean hasDevice(Long deptId) {
        return carService.hasDevice(deptId);
    }

    private boolean hasEmployee(Long deptId) {
        Boolean hasEmployee = departmentEmployeeDao.hasEmployee(deptId);
        return Objects.equals(hasEmployee, Boolean.TRUE);
    }

    @Override
    public BriefResDto get(Long deptId) {
        // TODO 校验权限

        Department department = departmentDao.get(deptId);
        return DepartmentConvertor.INSTANCE.toResDto(department);
    }

    @Override
    public StatisticResDto getAllSubStatisticInfoList(TokenUser tokenUser) {
        // TODO 校验权限

        List<Department> departmentList = getDepartmentListByUser(null, tokenUser);
        if (CollectionUtils.isEmpty(departmentList)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Department rootDept = getRootDepartment(departmentList);
        List<Long> deptIdList = departmentList.stream()
                .map(Department::getDeptId)
                .collect(Collectors.toList());
        List<StatisticResDto> statisticResDtoList = employeeService.statisticByDeptIdList(deptIdList);
        Map<Long, StatisticResDto> statisticResDtoMap = statisticResDtoList.stream()
                .collect(Collectors.toMap(StatisticResDto::getDeptId, Function.identity(), (oldVal, newVal) -> newVal));

        StatisticResDto root = null;
        for (Department department : departmentList) {
            Long deptId = department.getDeptId();
            StatisticResDto temp = statisticResDtoMap.computeIfAbsent(deptId, (id) -> new StatisticResDto());
            temp.setDeptId(deptId);
            temp.setDeptName(department.getDeptName());
            if (rootDept == department) {
                root = temp;
            } else {
                statisticResDtoMap.get(department.getParentId()).addSub(temp);
            }
        }
        if (Objects.nonNull(root)) {
            root.statics();
        }
        return root;
    }

    @Override
    public void update(TokenUser user, UpdateReqDto reqDto) {
        // TODO 校验权限

        Department department = DepartmentConvertor.INSTANCE.fromUpdateReqDto(reqDto);
        department.setEntId(user.getEntId());
        Integer affected = departmentDao.update(department);
        if (affected == 0) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(TransferReqDto reqDto) {
        // TODO 校验权限

        Department newParent = departmentDao.getLevelInfoById(reqDto.getNewParentId());
        if (Objects.isNull(newParent)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<Department> departmentList = doGetAllSubLevelInfoList(reqDto.getDeptId());
        Department department = departmentList.stream()
                .filter(dept -> Objects.equals(dept.getDeptId(), reqDto.getDeptId()))
                .findFirst()
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        department.setParent(newParent);
        departmentList.add(department);

        MultiValueMap<Long, Department> parentIdMap = departmentList.stream()
                .collect(Collectors.toMap(Department::getParentId,
                        Function.identity(),
                        (oldVal, newVal) -> newVal,
                        () -> MultiValueMap.multiValueMap(new HashMap<>())));
        setParent(department, parentIdMap);

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        departmentDao.updateParentId(department, now);
        for (List<Department> departments : ListUtil.partition(departmentList, TRANSFER_BATCH_SIZE)) {
            departmentDao.transfer(departments, now);
        }

        // refreshDeptCache(Collections.singletonList(department.getEntId()));
    }

    @Override
    public boolean allExist(Long entId, List<Long> deptIdList) {
        List<Long> exist = departmentDao.exist(entId, deptIdList);
        return deptIdList.size() == exist.size();
    }

    @Override
    public Department getDeptBrief(Long deptId) {
        // TODO 校验权限

        Department department = departmentDao.get(deptId);
        return department;
    }

    @Override
    public void updateSubAlarm(Boolean subAlarm, Long deptId) {
        departmentDao.updateSubAlarm(subAlarm,deptId);
    }

    @Override
    public String getDeptParentLink(Long deptId) {
        return departmentDao.getParentLink(deptId);
    }

    @Override
    public List<Department> getDepartmentByDeptIdList(List<Long> deptIdList) {
        return departmentDao.getList(deptIdList);
    }

    @Override
    public List<Long> getAllDeptId() {
        return departmentDao.getAllDeptId();
    }

    @Override
    public List<ObjectDto> getAllObjectDto() {
        return departmentDao.getAllObjectDto();
    }

    private void setParent(Department root, MultiValueMap<Long, Department> parentIdMap) {
        Long deptId = root.getDeptId();
        Collection<Department> collection = parentIdMap.getCollection(deptId);
        if (CollectionUtils.isEmpty(collection)) {
            return;
        }
        // 防止存在异常循环依赖的数据导致死循环
        parentIdMap.remove(deptId);
        for (Department department : collection) {
            department.setParent(root);
            setParent(department, parentIdMap);
        }
    }

    private List<Department> doGetAllSubLevelInfoList(Long deptId) {
        String parentLink = departmentDao.getParentLink(deptId);
        return departmentDao.getAllSubLevelInfoList(parentLink);
    }

    @Override
    public DeptBriefTreeResDto getDeptBriefTree(TokenUser user) {
        Long entId = user.getEntId();
        Assert.notNull(entId, DetailedErrorType.NOT_SUPPORT_OPERATING);
        List<Department> departmentList = getDepartmentListByUser(null, user);
        if (CollectionUtils.isEmpty(departmentList)) {
            return null;
        }
        Department rootDept = getRootDepartment(departmentList);
        List<DeptBriefTreeResDto> deptBriefTreeVoList = BeanUtil.copyToList(departmentList, DeptBriefTreeResDto.class);
        return DeptBriefTreeResDto.asTree(deptBriefTreeVoList, rootDept.getParentId());
    }

    private static Department getRootDepartment(List<Department> departmentList) {
        return departmentList.stream()
                .min(Comparator.comparing(Department::getDeptLevel))
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public List<Department> getDepartmentListByUser(Long deptId, TokenUser user) {
        DataPermissions dataPermissions = userService.getDataPermissions(user, true);
        boolean present = Optional.ofNullable(dataPermissions)
                .map(DataPermissions::getDeptIds)
                .isPresent();
        if (!present) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<Department> departmentList = departmentDao.getListByDeptIds(dataPermissions.getDeptIds());
        if (Objects.nonNull(deptId)) {
            Department root = departmentList.stream()
                    .filter(department -> Objects.equals(department.getDeptId(), deptId))
                    .findFirst()
                    .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
            departmentList.removeIf(department -> !department.getParentLink().contains(root.getParentLink()));
        }
        return departmentList;
    }

    @Override
    @Deprecated
    public GetDeptManagementResDto getDeptManagement(TokenUser user) {
        Long entId = user.getEntId();
        Assert.notNull(entId, DetailedErrorType.NOT_SUPPORT_OPERATING);

        DataPermissions dataPermissions = userService.getDataPermissions(user, true);
        List<Long> deptIdList = Optional.ofNullable(dataPermissions)
                .map(DataPermissions::getDeptIds)
                .orElse(Collections.emptyList());
        if (CollectionUtils.isEmpty(deptIdList)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        List<Department> departmentList = departmentDao.getListByDeptIds(deptIdList);
        if (CollectionUtils.isEmpty(departmentList)) {
            return null;
        }
        List<GetDeptManagementResDto> employeeStatisticList = departmentEmployeeDao.statisticByDepartment(deptIdList);
        List<GetDeptManagementResDto> carStatisticList = carService.statisticByDepartment(deptIdList);

        return mergeGetDeptManagementResDto(departmentList, employeeStatisticList, carStatisticList);
    }

    @Override
    public List<DeptBriefResDto> getDeptList(TokenUser user, String queryStr) {
        DataPermissions dataPermissions = userService.getDataPermissions(user, true);
        boolean present = Optional.ofNullable(dataPermissions)
                .map(DataPermissions::getDeptIds)
                .isPresent();
        if (!present) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return departmentDao.getDeptList(dataPermissions.getDeptIds(), queryStr);
    }

    @Override
    public DepartmentTreeResDto getDepartmentTree(TokenUser tokenUser) {
        return getDepartmentTree(tokenUser, null);
    }

    @Override
    public List<GetDepartmentResDto> getDepartment(TokenUser tokenUser, String queryStr) {
        DataPermissions dataPermissions = userService.getDataPermissions(tokenUser, true);
        if (CollectionUtils.isEmpty(dataPermissions.getDeptIds())) {
            return Collections.emptyList();
        }
        return departmentDao.getDepartment(dataPermissions.getDeptIds(), queryStr);
    }

    @Override
    public List<Long> getDeptIdListByUser(GetDeptIdListReqDto getDeptIdListReqDto) {
        Department employeeDepartment = departmentDao.getDepartmentByEmployeeId(getDeptIdListReqDto.getEmployeeId());
        Department root = departmentDao.get(getDeptIdListReqDto.getDeptId());
        if (Objects.isNull(root)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (!StringUtil.getLongListByPoint(root.getParentLink()).contains(employeeDepartment.getDeptId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        List<Department> departmentList = getSubDepartmentList(root);
        return departmentList.stream()
                .map(Department::getDeptId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> getDeptIdListByRole(Long employeeId, Long deptId, Long entId) {
        Boolean admin = userService.isAdmin(employeeId);
        Department root = departmentDao.get(deptId);
        List<Department> departmentList;
        if(Boolean.TRUE.equals(admin)){
            departmentList = departmentDao.getDepartmentList(entId);
        }else{
            if (deptId != null) {
                departmentList = getSubDepartmentList(root);
            } else {
                //没有挂靠部门时，相当于管理员！
                departmentList = departmentDao.getDepartmentList(entId);
            }
        }
        return departmentList.stream()
                .map(Department::getDeptId)
                .collect(Collectors.toList());
    }

    public  List<Long> getDeptIdListByDeptId(long deptId){
        Department root = departmentDao.get(deptId);
        if (Objects.isNull(root)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<Department> departmentList = getSubDepartmentList(root);
        return departmentList.stream()
                .map(Department::getDeptId)
                .collect(Collectors.toList());

    }

    @Override
    public RemoteDepartmentDto getDepartment(Long deptId) {
        return DepartmentConvertor.INSTANCE.toRemoteDepartmentDto(departmentDao.get(deptId));
    }

    @Override
    public List<RemoteDepartmentDto> getDepartmentByPage(Integer pageIndex, Integer pageSize) {
        Integer offset = pageSize * (pageIndex - 1);
        return cn.hutool.core.bean.BeanUtil.copyToList(departmentDao.getDepartmentByPage(offset, pageSize), RemoteDepartmentDto.class);
    }

    @Override
    public Long getDeptIdByEmployeeId(Long employeeId) {
        return departmentEmployeeDao.getDeptIdByEmployeeId(employeeId);
    }

    @Override
    public List<RemoteDepartmentDto> getDeptListByUser(Long employeeId) {
        Department employeeDepartment = departmentDao.getDepartmentByEmployeeId(employeeId);
        List<Department> departmentList = getSubDepartmentList(employeeDepartment);
        return DepartmentConvertor.INSTANCE.toRemoteDepartmentDtoList(departmentList);
    }

    @Override
    public List<DeptBriefResDto> getDepartmentList(TokenUser tokenUser) {
        List<Department> departmentList = getDepartmentListByUser(null, tokenUser);
        return DepartmentConvertor.INSTANCE.toDeptBriefResDtoList(departmentList);
    }

    private Map<Long, Integer> getDepartmentDeviceCount(List<Department> departmentList) {
        List<Long> deptIdList = departmentList.stream()
                .map(Department::getDeptId)
                .collect(Collectors.toList());
        return carService.getDepartmentDeviceCount(deptIdList);
    }

    private List<Department> getSubDepartmentList(Department root) {
        return departmentDao.getAllSubBriefInfoList(root.getParentLink());
    }

    private GetDeptManagementResDto mergeGetDeptManagementResDto(List<Department> departmentList, List<GetDeptManagementResDto> employeeStatisticList, List<GetDeptManagementResDto> carStatisticList) {
        List<GetDeptManagementResDto> resList = new ArrayList<>(departmentList.size());
        Map<Long /* 部门id */, Integer /* 直属成员数量 */> employeeStatisticMap = employeeStatisticList.stream()
                .collect(Collectors.toMap(GetDeptManagementResDto::getDeptId, GetDeptManagementResDto::getDirectlyEmployeeCnt, (oldVal, newVal) -> newVal));
        Map<Long /* 部门id */, Integer /* 部门内设备数量 */> carStatisticMap = carStatisticList.stream()
                .collect(Collectors.toMap(GetDeptManagementResDto::getDeptId, GetDeptManagementResDto::getDirectlyCarCnt, (oldVal, newVal) -> newVal));
        Department root = null;
        for (Department department : departmentList) {
            Long deptId = department.getDeptId();
            Integer deptLevel = department.getDeptLevel();
            if (Objects.isNull(root) || deptLevel < root.getDeptLevel()) {
                root = department;
            }
            GetDeptManagementResDto res = DepartmentConvertor.INSTANCE.toGetDeptManagementResDto(department);
            res.setDirectlyEmployeeCnt(employeeStatisticMap.getOrDefault(deptId, 0));
            res.setDirectlyCarCnt(carStatisticMap.getOrDefault(deptId, 0));
            resList.add(res);
        }
        GetDeptManagementResDto resDto = GetDeptManagementResDto.asTree(resList, root.getParentId());
        resDto.statics();
        return resDto;
    }

    @Override
    public List<Department> getListByDeptIds(List<Long> deptIds) {
        return departmentDao.getListByDeptIds(deptIds);
    }

    @Override
    public List<Long> queryChildrenIdList(Long deptId, Boolean subFlag, Boolean selfFlag) {
        List<Department> departmentList;
        Set<String> deptIdSet;
        if (Boolean.TRUE.equals(subFlag)) {
            String parentLink = departmentDao.getParentLink(deptId);
            departmentList = departmentDao.getAllSubLevelInfoList(parentLink);
            deptIdSet = departmentList.stream().map(Department::getDeptId).map(String::valueOf).collect(Collectors.toSet());

        } else {
            departmentList = departmentDao.getDirectSub(deptId);
            deptIdSet = departmentList.stream().map(Department::getDeptId).map(String::valueOf).collect(Collectors.toSet());
        }
        List<Long> deptIdList = deptIdSet.stream().map(Long::parseLong).collect(Collectors.toList());
        if (selfFlag) {
            deptIdList.add(deptId);
        }
        return deptIdList;
    }

    @Override
    public Department getVirtualDept(Long entId) {
        return departmentDao.getVirtualDept(entId);
    }

    @Override
    public void insert(Department department) {
        departmentDao.insert(department);
    }

    @Override
    public void refreshDeptCache(List<Long> entIdList) {
        if (CollectionUtils.isEmpty(entIdList)) {
            return;
        }
        List<Department> deptList = departmentDao.getDeptIdByEntIdList(entIdList);
        if (CollectionUtils.isEmpty(deptList)) {
            return;
        }
        Map<Long/* entId */, List<Long>/* deptId列表 */> entDeptMap = new HashMap<>();
        Map<Long/* deptId */, List<Long>/* 直属部门deptId列表 */> deptSubMap = new HashMap<>();
        Map<Long/* deptId */, List<Long>/* 所有子部门deptId列表 */> deptAllMap = new HashMap<>();
        for (Department department : deptList) {
            Long deptId = department.getDeptId();
            Long parentId = department.getParentId();
            List<Long> idList = StringUtil.getLongListByPoint(department.getParentLink());
            idList.remove(deptId);
            entDeptMap.computeIfAbsent(department.getEntId(), (ignore) -> new ArrayList<>())
                    .add(deptId);
            if (!Objects.equals(parentId, DepartmentConstant.ROOT_PARENT_ID)) {
                deptSubMap.computeIfAbsent(parentId, (ignore) -> new ArrayList<>())
                        .add(deptId);
            }
            for (Long id : idList) {
                deptAllMap.computeIfAbsent(id, (ignore) -> new ArrayList<>())
                        .add(deptId);
            }
        }
        refreshEntDept(entDeptMap);
        refreshDeptSub(deptSubMap);
        refreshDeptAll(deptAllMap);
    }

    @Override
    public RemoteDepartmentDto getRootDepartment(Long entId) {
        return DepartmentConvertor.INSTANCE.toRemoteDepartmentDto(getVirtualDept(entId));
    }

    @Override
    public void deleteOfEnt(Long entId) {
        departmentDao.deleteOfEnt(entId);
    }

    @Override
    public List<Department> getAllParentDept(Long deptId) {
        String parentLink = departmentDao.getParentLink(deptId);
        return departmentDao.getList(StringUtil.getLongListByPoint(parentLink));
    }

    @Override
    public DepartmentTreeResDto getDepartmentTree(TokenUser tokenUser, Long deptId) {
        List<Department> departmentList = getDepartmentListByUser(deptId, tokenUser);
        Department root = getRootDepartment(departmentList);

        Map<Long, Integer> departmentDeviceCount = getDepartmentDeviceCount(departmentList);

        List<DepartmentTreeResDto> departmentTreeResDtoList = DepartmentConvertor.INSTANCE.toDepartmentTreeResDtoList(departmentList);
        DepartmentTreeResDto departmentTreeResDto = DepartmentTreeResDto.asTree(departmentTreeResDtoList, root.getParentId());
        departmentTreeResDto.setAndSumDeviceCount(departmentDeviceCount);
        return departmentTreeResDto;
    }

    @Override
    public void updateRootDeptName(Long entId, String rootDeptName) {
        departmentDao.updateRootDeptName(entId, rootDeptName, LocalDateTime.now(ZoneOffset.UTC));
    }

    @Override
    public List<Long> getDeptIdsByEntId(Long entId) {
        List<Department> entIdList = departmentDao.getDeptIdByEntIdList(Lists.newArrayList(entId));
        return entIdList.stream().map(Department::getDeptId).collect(Collectors.toList());
    }

    private void refreshDeptAll(Map<Long, List<Long>> deptAllMap) {
        sResetPipeline(deptAllMap, RedisConstant::getDeptAllDeptKey);
    }

    private void refreshDeptSub(Map<Long, List<Long>> deptSubMap) {
        sResetPipeline(deptSubMap, RedisConstant::getDeptSubDeptKey);
    }

    private void refreshEntDept(Map<Long, List<Long>> entDeptMap) {
        sResetPipeline(entDeptMap, RedisConstant::getEntDeptIdsKey);
    }

    private void sResetPipeline(Map<Long, List<Long>> longListMap, Function<Long, String> keyFunc) {
        Map<String, List<String>> map = new HashMap<>(longListMap.size());
        for (Map.Entry<Long, List<Long>> entry : longListMap.entrySet()) {
            List<String> list = entry.getValue().stream().map(Objects::toString).collect(Collectors.toList());
            map.put(keyFunc.apply(entry.getKey()), list);
        }
        redisService.sResetPipeline(map);
    }
}
