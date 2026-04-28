package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.IdUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.device.EnterpriseDeviceCountResDto;
import com.swd.ljdw.api.pojo.device.RemoteUserTreeDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListReqDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntDeleteReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntUpdateReqDto;
import com.swd.ljdw.api.pojo.user.RemoteUserCountForSaleArchive;
import com.swd.ljdw.api.pojo.user.api.RemoteExportResDto;
import com.swd.ljdw.api.pojo.user.enterprise.*;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.TransactionUtils;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.commons.pojo.sync.SyncEnterpriseJoinMsg;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.EasyExcelUtils;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.user.constant.EnterpriseConstant;
import com.swd.ljdw.user.convertor.EnterpriseConvertor;
import com.swd.ljdw.user.entity.dto.EmployeeEnterpriseDto;
import com.swd.ljdw.user.entity.dto.EnterpriseDto;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.mid.ObjectDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.*;
import com.swd.ljdw.user.entity.dto.res.GetEnterpriseOrAdminResDto;
import com.swd.ljdw.user.entity.dto.res.GetOwnerListResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.*;
import com.swd.ljdw.user.entity.po.*;
import com.swd.ljdw.user.entity.pojo.*;
import com.swd.ljdw.user.entity.pojo.customapp.CustomApp;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.entity.pojo.vo.BelongCustomersVo;
import com.swd.ljdw.user.entity.pojo.vo.ServiceProviderInfoVo;
import com.swd.ljdw.user.entity.vo.CustomerOverviewVo;
import com.swd.ljdw.user.entity.vo.ResetPasswordVo;
import com.swd.ljdw.user.enums.PackClassfyEnum;
import com.swd.ljdw.user.mapper.core.*;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.util.EnterpriseTreeDelUtil;
import com.swd.ljdw.user.util.MD5PasswordUtil;
import com.swd.ljdw.user.util.RedissonUtils;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.multimap.ArrayListValuedHashMap;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Slf4j
@Service
public class EnterpriseServiceImpl implements EnterpriseService {
    @Autowired
    private EnterpriseDao enterpriseDao;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private CarService carService;
    @Autowired
    private UserService userService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private IProfitSharingConfigService profitSharingConfigService;
    @Autowired
    private ProfitSharingConfigMapper profitSharingConfigMapper;
    @Autowired
    private ProfitSharingConfigVersionMapper profitSharingConfigVersionMapper;
    @Autowired
    private ProfitSharingConfigLogMapper profitSharingConfigLogMapper;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private DepartmentEmployeeDao departmentEmployeeDao;
    @Autowired
    private UserRoleService userRoleService;
    @Autowired
    private AuthService authService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private IAccountInfoService accountInfoService;
    @Autowired
    private FuncPackService funcPackService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    @Lazy
    private EnterpriseService enterpriseService;
    @Autowired
    private CustomAppService customAppService;
    @Autowired
    private ThreadPoolTaskExecutor commonUserThreadPool;
    @Autowired
    private RedissonUtils redissonUtils;

    /** 批量查询直属设备数量批次大小 */
    private static final int DEVICE_COUNT_BATCH_SIZE = 100;

    // 暂未考虑插入过程中，从库中查询出来的相关数据变更的问题
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResDto create(TokenUser tokenUser, CreateReqDto reqDto) {
        // TODO 操作权限校验
        Enterprise current = enterpriseDao.getEnterpriseByEntId(tokenUser.getEntId());
        if (Objects.isNull(current)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        RoleConstant.Role role = RoleConstant.ENT_TYPE_SUPER_ROLE_MAP.get(reqDto.getEntType());
        if (Objects.isNull(role)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        // 企业
        Enterprise enterprise = EnterpriseConvertor.INSTANCE.fromCreateReqDto(reqDto);
        if (enterprise.getEntName().length() > BatchLimitConstant.MAX_COUNT_100){
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        enterprise.createNow();
        Enterprise targetParent = null;
        if (reqDto.getParentId() != null) {
            targetParent = enterpriseDao.getEnterpriseByEntId(reqDto.getParentId());
        }
        enterprise.setParent(targetParent == null ? current : targetParent);
        
        // 取消客户经理
        // if (!Objects.equals(current.getParentId(), EnterpriseConstant.ROOT_PARENT_ID)) {
        //     enterprise.setAccountManagerId(current.getAccountManagerId());
        // } else if (Objects.isNull(reqDto.getAccountManagerId())) {
        //     throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        // }

        // 部门
        Department department = new Department();
        department.createNow();
        department.setDeptId(enterprise.getEntId());
        department.setParent(Department.ROOT_PARENT);
        department.setEntId(enterprise.getEntId());
        department.setDeptName(enterprise.getEntName());

        //成员(超管)
        Employee employee = new Employee();
        employee.createNow();
        employee.setEmployeeId(enterprise.getEntId());
        employee.setUserName(reqDto.getUserName());
        employee.setNickName(enterprise.getEntName());
        employee.setPassword(reqDto.getPassword());
        employee.setEntId(enterprise.getEntId());

        // 成员部门关联
        DepartmentEmployee departmentEmployee = new DepartmentEmployee();
        departmentEmployee.createNow();
        departmentEmployee.setDeptId(department.getDeptId());
        departmentEmployee.setEmployeeId(employee.getEmployeeId());

        // 成员角色关联
        UserRole userRole = new UserRole();
        userRole.setId(SnowFlakeComponent.getInstance().nextId());
        userRole.setUserId(employee.getEmployeeId());
        userRole.setRoleId(role.getRoleId());

        // 账号
        List<AccountInfo> accountInfoList = AccountInfo.createAccountInfoForEnterprise(enterprise);

        enterpriseDao.insert(enterprise);
        departmentService.insert(department);
        try {
            employeeService.insert(employee);
        } catch (DuplicateKeyException e) {
            throw new BaseException(ErrorTranslateCode.USER_NAME_ALREADY_EXIST);
        }
        departmentEmployeeDao.insert(departmentEmployee);
        userRoleService.insert(userRole);
        accountInfoService.insertBatch(accountInfoList);

        /* 20250205 取消客户下级清单缓存
        List<String> parentEntKeys = StringUtil.getLongListByPoint(enterprise.getParentLink()).stream()
                .filter(id -> !Objects.equals(id, enterprise.getEntId()))
                .map(RedisConstant::getEntAllEnterpriseKey)
                .collect(Collectors.toList());
        String entIdStr = Objects.toString(enterprise.getEntId());
        redisService.sAddPipeline(parentEntKeys, entIdStr);
        redisService.addToSet(RedisConstant.getEntSubEnterpriseKey(enterprise.getParentId()), Objects.toString(entIdStr));
        redisService.addToSet(RedisConstant.getEntDeptIdsKey(department.getEntId()), Objects.toString(department.getDeptId()));
        */

        TransactionUtils.afterCommitSyncExecute(() -> {
            // 删除父级客户树缓存
            EnterpriseTreeDelUtil.addEntChildStructCache(enterprise.getParentId(), enterprise.getEntId(), enterprise);
            EnterpriseJoin enterpriseJoin = EnterpriseConvertor.INSTANCE.toEnterpriseJoin(enterprise);
            mqProducer.sendSyncEnterpriseJoinMsg(new SyncEnterpriseJoinMsg(Collections.singletonList(enterpriseJoin), null, null));
        });
        
        return get(enterprise.getEntId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(TokenUser tokenUser, Long entId) {
        if (Objects.equals(tokenUser.getEntId(), entId)){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        Enterprise ent = enterpriseDao.getById(entId);
        if (Objects.isNull(ent)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        checkEntAuth(tokenUser.getEntId(),ent.getParentLink());
        // 账户金额非空
        if (accountInfoService.isNotEmpty(entId)) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 有下级的客户不可删除
        if (enterpriseDao.hasSub(entId) > 0){
            throw new BaseException(ErrorTranslateCode.SUB_ENT_WITHIN_THE_ENT);
        }
        // 有设备的客户不可删除
        Integer countByEntId = carService.getCountByEntId(entId);
        if (Objects.isNull(countByEntId) || countByEntId > 0){
            throw new BaseException(ErrorTranslateCode.DEVICES_WITHIN_THE_ENT);
        }

        employeeService.deleteOfEnt(entId);
        departmentService.deleteOfEnt(entId);
        enterpriseDao.delete(entId, LocalDateTime.now(ZoneOffset.UTC));
        
        /* 20250205 取消客户下级清单缓存
        List<String> parentEntKeys = StringUtil.getLongListByPoint(ent.getParentLink()).stream()
                .filter(id -> !Objects.equals(id, ent.getEntId()))
                .map(RedisConstant::getEntAllEnterpriseKey)
                .collect(Collectors.toList());
        String entIdStr = Objects.toString(ent.getEntId());

        redisService.delToSet(RedisConstant.getEntSubEnterpriseKey(ent.getParentId()), entIdStr);
        redisService.sRemovePipeline(parentEntKeys, entIdStr);
        redisService.del(RedisConstant.getEntDeptIdsKey(entId));
        */
        // 删除自己父级的缓存
//        commonUserThreadPool.submit(()->{
//            log.info("组织树开始删除父级客户树缓存");
//            long l = System.currentTimeMillis();
//            EnterpriseTreeDelUtil.addOrUpdateMethod(ent.getParentLink());
//            this.countAllChildrenDeviceByEntId(EnterpriseTreeDelUtil.getRootEntId(ent.getParentLink()), EnterpriseTreeDelUtil.getEntIdByParentLink(ent.getParentLink()));
//            log.info("组织树删除父级客户树缓存完成，耗时：{}ms", System.currentTimeMillis() - l);
//        });
//        this.refreshChildStruct(ent.getParentLink());

        this.cleanToken(entId);
        // 同步删除客户价格
        funcPackService.deleteEnt(new RemoteEntDeleteReqDto(entId));
        // 同步删除客户商标
        CustomApp customApp = customAppService.getAppInfoByEntId(entId);
        if (Objects.nonNull(customApp)) {
            customAppService.removeById(customApp.getId());
        }
        TransactionUtils.afterCommitSyncExecute(() -> {
            EnterpriseTreeDelUtil.delEntChildStructCache(ent.getParentId(), entId);
            EnterpriseJoin enterpriseJoin = new EnterpriseJoin(entId, null, null, null);
            mqProducer.sendSyncEnterpriseJoinMsg(new SyncEnterpriseJoinMsg(null, null, Collections.singletonList(enterpriseJoin)));
        });
    }

    @Override
    public StatisticResDto getAllSubStatistcInfoList(Long entId) {
        // TODO 操作权限校验

        List<StatisticResDto> statisticResDtoList = doGetAllSubStatistcInfoList(entId);
        return StatisticResDto.getAndStatistic(statisticResDtoList);
    }

    private List<StatisticResDto> doGetAllSubStatistcInfoList(Long entId) {
        List<Enterprise> enterpriseList = getAllSubBriefInfoList(entId);
        if (CollectionUtils.isEmpty(enterpriseList)) {
            return Collections.emptyList();
        }

        List<StatisticResDto> statisticResDtoList = new LinkedList<>();
        Map<Long, StatisticResDto> statisticResDtoMap = new HashMap<>(enterpriseList.size());
        for (Enterprise enterprise : enterpriseList) {
            StatisticResDto statisticResDto = EnterpriseConvertor.INSTANCE.toStatisticResDto(enterprise);
            statisticResDtoMap.put(statisticResDto.getEntId(), statisticResDto);

            Long parentId = enterprise.getParentId();
            if (Objects.equals(parentId, entId)) {
                statisticResDtoList.add(statisticResDto);
                continue;
            }
            StatisticResDto parent = statisticResDtoMap.get(parentId);
            if (Objects.nonNull(parent)) {
                parent.addSub(statisticResDto);
            }
        }

        return statisticResDtoList;
    }

    private List<Enterprise> getAllSubBriefInfoList(Long entId) {
        String parentLink = enterpriseDao.getParentLink(entId);
        return enterpriseDao.getAllSubBriefInfoList(parentLink);
    }

    @Override
    public IPage<ResDto> getDirectlySubPage(GetDirectlySubPageReqDto reqDto) {
        // TODO 操作权限校验

        if (Objects.isNull(reqDto) || Objects.isNull(reqDto.getEntId())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Page<Enterprise> page = Page.of(reqDto.getPageIndex(), reqDto.getPageSize());
        IPage<Enterprise> enterprisePage = enterpriseDao.getDirectlySubPage(page, reqDto);
        List<Long> accountManagerIdList = enterprisePage.getRecords()
                .stream()
                .map(Enterprise::getAccountManagerId)
                .collect(Collectors.toList());
        Map<Long, String> accountManagerMap = employeeService.getNickNameById(accountManagerIdList);
        return enterprisePage.convert(enterprise -> convert(enterprise, accountManagerMap));
    }

    private ResDto convert(Enterprise enterprise, Map<Long, String> accountManagerMap) {
        ResDto dto = EnterpriseConvertor.INSTANCE.toResDto(enterprise);
        if (!CollectionUtils.isEmpty(accountManagerMap)) {
            dto.setAccountManager(accountManagerMap.get(enterprise.getAccountManagerId()));
        }
        return dto;
    }

    @Override
    @Transactional
    public void update(TokenUser tokenUser, UpdateReqDto reqDto) {
        // TODO 操作权限校验
        Enterprise current = enterpriseDao.getEnterpriseByEntId(tokenUser.getEntId());
        if (Objects.isNull(current)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Enterprise oldEnterprise = enterpriseDao.getEnterpriseByEntId(reqDto.getEntId());
        // 校验是否是修改自己的组织类型
        if (
                reqDto.getEntType() != null
                && !Objects.equals(oldEnterprise.getEntType(), reqDto.getEntType())
                && Objects.equals(current.getEntId(), reqDto.getEntId())) {
            throw new BaseException(ErrorTranslateCode.NOT_MEETING_OPERATING_CONDITIONS);
        }
        
        Enterprise newEnterprise = EnterpriseConvertor.INSTANCE.fromUpdateReqDto(reqDto);
        newEnterprise.setEntType(reqDto.getEntType());
        newEnterprise.setUpdateTime(LocalDateTime.now(ZoneOffset.UTC));
        if (!Objects.equals(current.getParentId(), EnterpriseConstant.ROOT_PARENT_ID)) {
            // 非斯沃德不能改客户经理
            newEnterprise.setAccountManagerId(null);
        }
        if (StringUtils.isNotBlank(newEnterprise.getEntName()) && newEnterprise.getEntName().length() > BatchLimitConstant.MAX_COUNT_100){
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        enterpriseDao.update(newEnterprise);
        // 如果修改了客户类型，则需要更新角色
        if (reqDto.getEntType() != null && !Objects.equals(oldEnterprise.getEntType(), newEnterprise.getEntType())) {
            RoleConstant.Role newRole = RoleConstant.ENT_TYPE_SUPER_ROLE_MAP.get(reqDto.getEntType());
            Employee supperAdminOfEnt = employeeService.getSupperAdminOfEnt(reqDto.getEntId());
            if (newRole == null || supperAdminOfEnt == null) {
                throw new BaseException(ErrorTranslateCode.ROLE_DOES_NOT_EXIST);
            }
            userRoleService.update(newRole.getRoleId(), supperAdminOfEnt.getEmployeeId());
        }

        if (Objects.nonNull(newEnterprise.getEntName())) {
            departmentService.updateRootDeptName(newEnterprise.getEntId(), newEnterprise.getEntName());

            // 同步更新客户价格表里的客户名称
            RemoteEntUpdateReqDto entUpdateReqDto = BeanUtil.copyProperties(newEnterprise, RemoteEntUpdateReqDto.class);
            funcPackService.updateEnt(entUpdateReqDto);
        }
        TransactionUtils.afterCommitSyncExecute(() -> {
            oldEnterprise.setEntName(newEnterprise.getEntName());
            oldEnterprise.setEntType(newEnterprise.getEntType());
            EnterpriseTreeDelUtil.updateEntChildStructCache(oldEnterprise);
        });
    }

    @Override
    @Transactional
    public void updateServiceProvider(TokenUser tokenUser, EntServiceProviderUpdateDto serviceDto) {
        Long entId = serviceDto.getEntId();
        Enterprise enterpriseByEntId = enterpriseDao.getEnterpriseByEntId(entId);
        if (enterpriseByEntId == null){
            throw new NullPointerException();
        }
        checkEntAuth(tokenUser.getEntId(),enterpriseByEntId.getParentLink());
        if (serviceDto.getEntName() != null){
            if (serviceDto.getEntName().length() > 50){
                throw new RuntimeException();
            }
            //修改客户名称
            enterpriseDao.updateInfo(serviceDto);
        }
        if (serviceDto.getAccountManager() != null ||
                serviceDto.getLinkMan() != null ||
                serviceDto.getPhone() != null ||
                serviceDto.getAddress() != null ||
                serviceDto.getEmail() != null ||
                serviceDto.getRemark() != null){
            //修改管理员信息
            Employee employee = new Employee();
            employee.setNickName(serviceDto.getAccountManager());
            employee.setLinkMan(serviceDto.getLinkMan());
            employee.setPhone(serviceDto.getPhone());
            employee.setAddress(serviceDto.getAddress());
            employee.setEmail(serviceDto.getEmail());
            employee.setRemark(serviceDto.getRemark());
            employee.setEmployeeId(enterpriseByEntId.getAccountManagerId());
            employeeService.updateInfo(employee);
        }
        //父级
        Enterprise enterpriseParent = enterpriseDao.getEnterpriseByEntId(enterpriseByEntId.getParentId());
        //
        ProfitSharingSettingDTO profitSharingSettingDTO = settingRangeHandlerByAdd(enterpriseParent, enterpriseByEntId, true);
        BigDecimal minDeviceServiceProportion = profitSharingSettingDTO.getMinDeviceServiceProportion();
        BigDecimal maxDeviceServiceProportion = profitSharingSettingDTO.getMaxDeviceServiceProportion();
        if (serviceDto.getDeviceServiceProportion() != null){
            //设备服务类 修改分润比例
            BigDecimal deviceServiceProportion = serviceDto.getDeviceServiceProportion();
            if(deviceServiceProportion.compareTo(minDeviceServiceProportion) < 0
                    || deviceServiceProportion.compareTo(maxDeviceServiceProportion) > 0 ){
                throw new RuntimeException();
            }
            //更新
            profitSharingConfigMapper.updateByEntIdandType(serviceDto.getEntId(),PackClassfyEnum.DEVICE_SERVICE.getType(),serviceDto.getDeviceServiceProportion());
        }
        if (serviceDto.getSoftwareServiceProportion() != null){
            //软件服务 修改分润比例
            BigDecimal minSoftwareServiceProportion = profitSharingSettingDTO.getMinSoftwareServiceProportion();
            BigDecimal maxSoftwareServiceProportion = profitSharingSettingDTO.getMaxSoftwareServiceProportion();
            BigDecimal softwareServiceProportion = serviceDto.getSoftwareServiceProportion();
            if(softwareServiceProportion.compareTo(minSoftwareServiceProportion) < 0
                    || softwareServiceProportion.compareTo(maxSoftwareServiceProportion) > 0 ){
                throw new RuntimeException();
            }
            //更新
            profitSharingConfigMapper.updateByEntIdandType(serviceDto.getEntId(),PackClassfyEnum.SOFTWARE_SERVICE.getType(),serviceDto.getDeviceServiceProportion());
        }
        if (serviceDto.getDeviceActiveProportion() != null){
            //设备激活类 修改分润比例
            BigDecimal minDeviceActiveProportion = profitSharingSettingDTO.getMinDeviceActiveProportion();
            BigDecimal maxDeviceActiveProportion = profitSharingSettingDTO.getMaxDeviceActiveProportion();
            BigDecimal deviceActiveProportion = serviceDto.getDeviceActiveProportion();
            if(deviceActiveProportion.compareTo(minDeviceActiveProportion) < 0
                    || deviceActiveProportion.compareTo(maxDeviceActiveProportion) > 0 ){
                throw new RuntimeException();
            }
            //更新
            profitSharingConfigMapper.updateByEntIdandType(serviceDto.getEntId(),PackClassfyEnum.DEVICE_ACTIVE.getType(),serviceDto.getDeviceServiceProportion());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(TokenUser tokenUser, TransferReqDto reqDto, Boolean isTransferAll) {
        Enterprise transferTargetEnt = enterpriseDao.getById(reqDto.getEntId());
        Long oldParentId = transferTargetEnt.getParentId();
        Long newParentId = reqDto.getNewParentId();
        Long entId = reqDto.getEntId();
        if (Objects.isNull(transferTargetEnt)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 用于删除缓存
        String targetEntParentLink = transferTargetEnt.getParentLink();
        checkEntAuth(tokenUser.getEntId(),transferTargetEnt.getParentLink());

        Enterprise newParent = enterpriseDao.getById(reqDto.getNewParentId());
        if (Objects.isNull(newParent)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 用于删除缓存
        String newEntParentLink = newParent.getParentLink();
        
        if (Objects.equals(transferTargetEnt.getEntId(), newParent.getEntId())
                || isChildOfTargetEntId(transferTargetEnt.getEntId(), newParent)) {
            //不允许转移给自己或者自己下级
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        boolean targetIsDistributor = EntType.DISTRIBUTOR.isMatch(transferTargetEnt.getEntType());
        boolean targetIsGov = EntType.GOVERNMENT_ENTERPRISE.isMatch(transferTargetEnt.getEntType());
        boolean newParentIsDistributor = EntType.DISTRIBUTOR.isMatch(newParent.getEntType());
        if ((targetIsDistributor || targetIsGov) && !newParentIsDistributor) {
            // 经销商、政企仅可转给经销商
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        List<Enterprise> enterpriseList = enterpriseDao.getAllSubLevelInfoList(transferTargetEnt.getParentLink());
        enterpriseList.stream()
                .filter(item -> Objects.equals(item.getEntId(), transferTargetEnt.getEntId()))
                .forEach(item -> item.setParentId(newParent.getEntId()));
        ArrayListValuedHashMap<Long, Enterprise> parentIdMap = new ArrayListValuedHashMap<>();
        for (Enterprise enterprise : enterpriseList) {
            parentIdMap.put(enterprise.getParentId(), enterprise);
        }
        setParent(newParent, parentIdMap);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        List<Long> entIdList = new ArrayList<>();
        for (Enterprise enterprise : enterpriseList) {
            enterprise.setUpdateTime(now);
            enterpriseDao.updateParent(enterprise);
            entIdList.add(enterprise.getEntId());
        }
        entIdList.add(newParent.getEntId());

        /* 20250205 取消客户下级清单缓存
        List<Long> entIdListNeedRefresh = new ArrayList<>();
        entIdListNeedRefresh.add(newParent.getEntId());
        if (!Objects.equals(transferTargetEnt.getParentId(), EnterpriseConstant.ROOT_PARENT_ID)) {
            entIdListNeedRefresh.add(transferTargetEnt.getParentId());
        }
        refreshEntSubCache(entIdListNeedRefresh);
        refreshEntAllCache(entIdListNeedRefresh);
        */

        funcPackService.updateChildEntVersionConfig(newParent.getEntId(), transferTargetEnt.getEntId(), newParent.getEntLevel() + 1, entIdList);
        TransactionUtils.afterCommitSyncExecute(() -> {
            // 清除客户树缓存,单个转移进行刷新
            if (!isTransferAll){
                EnterpriseTreeDelUtil.transferEntChildStructCache(oldParentId, newParentId, entId);
            }
            List<EnterpriseJoin> enterpriseJoinList = EnterpriseConvertor.INSTANCE.toEnterpriseJoinList(enterpriseList);
            mqProducer.sendSyncEnterpriseJoinMsg(new SyncEnterpriseJoinMsg(null, enterpriseJoinList, null));
        });
    }

    private void setParent(Enterprise root, ArrayListValuedHashMap<Long, Enterprise> parentIdMap) {
        Long entId = root.getEntId();
        List<Enterprise> collection = parentIdMap.remove(entId);
        if (CollectionUtils.isEmpty(collection)) {
            return;
        }
        for (Enterprise enterprise : collection) {
            enterprise.setParent(root);
            setParent(enterprise, parentIdMap);
        }
    }

    @Override
    public ResDto get(Long entId) {
        // TODO 操作权限校验

        Enterprise enterprise = enterpriseDao.getById(entId);
        if (Objects.isNull(enterprise)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 不用修改，单个参数
        List<Employee> supperAdminOfEnt = employeeService.getSupperAdminOfEnt(Collections.singleton(entId));
        Employee employee = CollectionUtils.firstElement(supperAdminOfEnt);
        if (Objects.isNull(employee)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        ResDto resDto = EnterpriseConvertor.INSTANCE.toResDto(enterprise);
        List<Employee> employeeList = employeeService.getByIds(Arrays.asList(employee.getEmployeeId(), enterprise.getAccountManagerId()));
        Map<Long, String> userNameMap = employeeList.stream()
                .collect(Collectors.toMap(Employee::getEmployeeId, Employee::getUserName));
        resDto.setEmployeeId(employee.getEmployeeId());
        resDto.setUserName(userNameMap.get(employee.getEmployeeId()));
        resDto.setAccountManager(userNameMap.get(enterprise.getAccountManagerId()));
        return resDto;
    }



    private ResDto getV2(Long entId) {
        Enterprise enterprise = enterpriseDao.getById(entId);
        if (Objects.isNull(enterprise)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (!EntType.DISTRIBUTOR.getValue().equals(enterprise.getEntType())){
            String parentLink = enterprise.getParentLink();
            String[] split = parentLink.split("\\.");
            List<Long> parentIds = Arrays.stream(split).filter(StringUtils::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
            for (int i = (parentIds.size() -1); i < parentIds.size(); i--) {
                Long parentId = parentIds.get(i);
                Enterprise parentEnterprise = enterpriseDao.getEnterpriseByEntId(parentId);
                if (EntType.DISTRIBUTOR.getValue().equals(parentEnterprise.getEntType())){
                    enterprise = parentEnterprise;
                    break;
                }
            }
        }
        // 不用修改，单个参数
        List<Employee> supperAdminOfEnt = employeeService.getSupperAdminOfEnt(Collections.singleton(entId));
        Employee employee = CollectionUtils.firstElement(supperAdminOfEnt);
        if (Objects.isNull(employee)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        ResDto resDto = EnterpriseConvertor.INSTANCE.toResDto(enterprise);
        List<Employee> employeeList = employeeService.getByIds(Arrays.asList(employee.getEmployeeId(), enterprise.getAccountManagerId()));
        Map<Long, String> userNameMap = employeeList.stream()
                .collect(Collectors.toMap(Employee::getEmployeeId, Employee::getUserName));
        resDto.setEmployeeId(employee.getEmployeeId());
        resDto.setUserName(userNameMap.get(employee.getEmployeeId()));
        resDto.setAccountManager(userNameMap.get(enterprise.getAccountManagerId()));
        return resDto;
    }

    
    @Override
    public ResDto getBaseEnt(Long entId) {
        // TODO 操作权限校验
        
        Enterprise enterprise = enterpriseDao.getById(entId);
        if (Objects.isNull(enterprise)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return EnterpriseConvertor.INSTANCE.toResDto(enterprise);
    }

    @Override
    public boolean exist(Long entId) {
        return Objects.nonNull(enterpriseDao.exist(entId));
    }

//    @Override
//    public EnterpriseTreeResDto getEnterpriseTree(TokenUser tokenUser) {
//        List<EnterpriseTreeResDto> enterpriseTree = getEnterpriseTree(tokenUser, null, true, 4, 1);
//        if (CollectionUtils.isEmpty(enterpriseTree)) {
//            return null;
//        }
//        return enterpriseTree.get(0);
//    }

    @Override
    public List<Enterprise> getEnterpriseListByUser(Long entId, TokenUser user, boolean subFlag) {
        Enterprise userEnt = enterpriseDao.getEnterpriseByEntId(user.getEntId());
        List<Enterprise> enterpriseList;
        if (entId != null) {
            Enterprise rootEnt = enterpriseDao.getEnterpriseByEntId(entId);
            if (rootEnt == null || !rootEnt.getParentLink().startsWith(userEnt.getParentLink())) {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }
            enterpriseList = enterpriseDao.getAllSubEntByParentLink(rootEnt.getParentLink());
        } else {
            enterpriseList = enterpriseDao.getAllSubEntByParentLink(userEnt.getParentLink());
        }
        return enterpriseList;
    }


    private Integer countEnterpriseChildByUser(String parentLink, Long entId ,boolean subFlag) {

        // 不包含自己
        return enterpriseDao.countChildren(parentLink, entId, subFlag) - 1;
    }

    @Override
    public List<GetEnterpriseOrAdminResDto> getEnterpriseOrAdmin(TokenUser tokenUser, String queryStr, Boolean subFlag, Integer limitSize) {
        Enterprise root = enterpriseDao.getById(tokenUser.getEntId());
        if (Objects.isNull(root)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return enterpriseDao.getEnterpriseOrAdmin(root.getEntId(), root.getParentLink(), queryStr, subFlag, limitSize);
    }

    @Override
    public Map<Long, EnterpriseDeviceCountResDto> getEnterpriseDeviceCount(List<Enterprise> enterpriseList, Boolean needRefreshDeviceCount) {
        Map<Long, EnterpriseDeviceCountResDto> countMap = new HashMap<>(enterpriseList.size());
        if (enterpriseList.size() <= DEVICE_COUNT_BATCH_SIZE) {
            List<Long> entIdList = enterpriseList.stream().map(Enterprise::getEntId).collect(Collectors.toList());
            countMap.putAll(carService.getEnterpriseDeviceCount(entIdList));
        } else {
            // 统计整个设备表的
            Map<Long, EnterpriseDeviceCountResDto> enterpriseDeviceCount = Maps.newHashMap();
            if (needRefreshDeviceCount){
                enterpriseDeviceCount = carService.getEnterpriseDeviceAllCount();
            } else {
                enterpriseDeviceCount = Maps.newHashMap();
            }
            final Map<Long, EnterpriseDeviceCountResDto> finalEnterpriseDeviceCount = enterpriseDeviceCount;
            enterpriseList.forEach(enterprise -> {
                EnterpriseDeviceCountResDto count = finalEnterpriseDeviceCount.get(enterprise.getEntId());
                if (Objects.isNull(count)) {
                    count = new EnterpriseDeviceCountResDto(enterprise.getEntId(), 0, 0, 0, 0, 0, 0, 0, 0, 0 ,0, 0);
                }
                countMap.put(enterprise.getEntId(), count);
            });
        }
        return countMap;
    }

    @Override
    public List<Long> getEntIdListByUser(TokenUser user, Long entId, boolean subFlag) {
        // TODO 权限校验

        List<Enterprise> enterpriseList = getEnterpriseListByUser(entId, user, subFlag);
        return enterpriseList.stream()
                .map(Enterprise::getEntId)
                .collect(Collectors.toList());
    }

    @Override
    public List<RemoteEnterpriseDto> getEntListByUser(TokenUser user) {
        List<Enterprise> enterpriseList = getEnterpriseListByUser(user.getEntId(), user, true);
        return EnterpriseConvertor.INSTANCE.toRemoteEnterpriseDtoList(enterpriseList);
    }

    @Override
    public List<EnterpriseBriefInfoResDto> getEnterpriseList(TokenUser tokenUser) {
        List<Enterprise> enterpriseList = getEnterpriseListByUser(tokenUser.getEntId(), tokenUser, true);
        return EnterpriseConvertor.INSTANCE.toEnterpriseBriefInfoResDtoList(enterpriseList);
    }

    @Override
    public RemoteEnterpriseChangeInfoResDto getEnterpriseChangeInfoById(Long entId) {
        return enterpriseDao.getEnterpriseChangeInfoById(entId);
    }

    @Override
    public EnterpriseDetailInfoVo selectEnterpriseDetailInfo(TokenUser tokenUser, EntDetailInfoDto entInfoDetailDto) {
        if (Objects.isNull(entInfoDetailDto.getEntId())){
            throw new NullPointerException();
        }
        Enterprise enterpriseByEntId = enterpriseDao.getEnterpriseByEntId(entInfoDetailDto.getEntId());
        checkEntAuth(tokenUser.getEntId(),enterpriseByEntId.getParentLink());
        EnterpriseDetailInfoVo enterpriseList = enterpriseDao.selectEnterpriseDetailInfo(entInfoDetailDto);
        if (Objects.isNull(enterpriseList)){
            return null;
        }
        return enterpriseList;
    }


    @Override
    @Transactional
    public void enterpriseSwitch(TokenUser tokenUser, EntSwitchDto switchDto) {
        Enterprise enterpriseByEntId = enterpriseDao.getEnterpriseByEntId(switchDto.getEntId());
        if (switchDto.getEntSwitch() == null || enterpriseByEntId == null){
            throw new NullPointerException();
        }
        checkEntAuth(tokenUser.getEntId(),enterpriseByEntId.getParentLink());
        //修改企业组织状态 禁用/启用
        enterpriseDao.updateEntSwitch(switchDto);
        // 所有企业组织用户 禁用/启用
        employeeService.updateStatus(switchDto);
        cleanToken(switchDto.getEntId());
        // 删除客户树缓存
//        EnterpriseTreeDelUtil.addOrUpdateMethod(enterpriseByEntId.getParentLink());
        EnterpriseTreeDelUtil.updateSwitchEntChildStructCache(switchDto.getEntId(), switchDto.getEntSwitch(), enterpriseByEntId.getParentId());
    }

    @Override
    public IPage<EnterpriseInfoVo> selectEnterpriseInfo(TokenUser tokenUser, EntInfoDto entInfoDto) {
        if (Objects.nonNull(entInfoDto.getEntId())) {
            authService.checkEntAuth(tokenUser, entInfoDto.getEntId());
        } else {
            entInfoDto.setEntId(tokenUser.getEntId());
        }

        Long pageNo = entInfoDto.getPageIndex();
        Long pageSize = entInfoDto.getPageSize();
        Page<EnterpriseInfoVo> queryPage = Page.of(pageNo, pageSize);
        IPage<EnterpriseInfoVo> page = enterpriseDao.selectEnterpriseInfo(queryPage, entInfoDto);
        List<EnterpriseInfoVo> enterpriseList = page.getRecords();
        if (CollectionUtils.isEmpty(enterpriseList)){
            return null;
        }

        List<Long> entIdLIst = enterpriseList.stream()
                .map(EnterpriseInfoVo::getEntId)
                .collect(Collectors.toList());

        Map<Long/* entId */, Integer/* count */> map = carService.getCountByEntIdList(entIdLIst);

        if (Objects.isNull(map)){
            enterpriseList.forEach(e -> e.setDeviceCount(0));
            return page;
        }

        for (EnterpriseInfoVo e : enterpriseList) {
            Integer count = map.get(e.getEntId());
            if (count != null){
                e.setDeviceCount(count);
            }
        }
        return page;
    }

    @Override
    public void selectEnterpriseInfoExport(TokenUser tokenUser, EntInfoDto entInfoDto, HttpServletResponse response) {
        if (Objects.nonNull(entInfoDto.getEntId())) {
            authService.checkEntAuth(tokenUser, entInfoDto.getEntId());
        } else {
            entInfoDto.setEntId(tokenUser.getEntId());
        }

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
                    .head(excelHeaderBuilderService.getEnterpriseInfoHeaders(tokenUser))
                    // .registerConverter(LocalDateTimeConvertor.INSTANCE)
                    .build();
            WriteSheet writeSheet = EasyExcel.writerSheet().build();
            Map<Integer, String> entTypeTransMap = languageTransService.translate(TranslationTypeEnum.EXPORT, EntType.TRANS_CODE_LIST, tokenUser.getLang());
            Map<Integer, String> statusTransMap = languageTransService.translate(TranslationTypeEnum.EXPORT, Status.TRANS_CODE_LIST, tokenUser.getLang());
            entInfoDto.setPageSize(-1L);
            IPage<EnterpriseInfoVo> page = this.selectEnterpriseInfo(tokenUser, entInfoDto);
            List<EnterpriseInfoVo> enterpriseInfoVos = Objects.isNull(page) ? Collections.emptyList() : page.getRecords();
            List<EnterpriseInfoExportVo> enterpriseInfoExportVoList = enterpriseInfoVos.stream()
                            .map(vo -> {
                                EnterpriseInfoExportVo exportVo = EnterpriseConvertor.INSTANCE.enterpriseInfoVoToEnterpriseInfoExportVo(vo);
                                exportVo.setStatusStr(statusTransMap.get(Status.getByCode(vo.getStatus()).getTransCode()));
                                exportVo.setEntTypeStr(entTypeTransMap.get(EntType.getByValue(vo.getEntType()).getTransCode()));
                                exportVo.setCreateTime(DateTimeUtil.convertUtc0ToLocalTime(exportVo.getCreateTime(), tokenUser.getTimeZone(), tokenUser.getTimeScale()));
                                return exportVo;
                            }).collect(Collectors.toList());
            excelWriter.write(enterpriseInfoExportVoList, writeSheet);
        } finally {
            if (Objects.nonNull(excelWriter)) {
                excelWriter.finish();
            }
        }
    }

    @Override
    public Enterprise getEnterpriseByEntId(Long entId) {
        return enterpriseDao.getEnterpriseByEntId(entId);
    }

    @Override
    public void updateSubAlarm(Boolean subAlarm, Long entId) {
        enterpriseDao.updateSubAlarm(subAlarm,entId);
    }

    @Override
    public List<Long> getAllChildId(Long voEntId) {
        String parentLink = enterpriseDao.getParentLink(voEntId);

        return enterpriseDao.getAllChild(parentLink);
    }
    //服务商企业组织表
    //ProfitSharingConfig 分润配置表
    //
    @Override
    @Transactional
    public ServiceProviderAddUserVo addServiceProvider(TokenUser tokenUser, ServiceProviderCreateDto serviceProviderCreateDto) {
        Enterprise enterpriseByEntId = enterpriseDao.getEnterpriseByEntId(tokenUser.getEntId());
        if (enterpriseByEntId == null || !enterpriseByEntId.getEntType().equals(EnterpriseConstant.EntType.SERVICE_PROVIDER.getType())){
            throw new NullPointerException();
        }
        if (enterpriseByEntId.getEntLevel().equals(ProfitSharingConstant.Tier_3_Service_Provider)){
            throw new NullPointerException();
        }
        if (serviceProviderCreateDto.getEntName().length() >= 50){
            throw new RuntimeException();
        }
        if (serviceProviderCreateDto.getUserName() == null){
            throw new NullPointerException();
        }
        if (serviceProviderCreateDto.getAccountManager() == null){
            throw new NullPointerException();
        }

        ProfitSharingSettingDTO settingRange = settingRangeHandlerByAdd(enterpriseByEntId,null,false);
        BigDecimal minDeviceServiceProportion = settingRange.getMinDeviceServiceProportion();
        BigDecimal maxDeviceServiceProportion = settingRange.getMaxDeviceServiceProportion();
        BigDecimal deviceServiceProportion = serviceProviderCreateDto.getDeviceServiceProportion();
        if(deviceServiceProportion.compareTo(minDeviceServiceProportion) < 0
                || deviceServiceProportion.compareTo(maxDeviceServiceProportion) > 0 ){
            throw new RuntimeException();
        }

        BigDecimal minSoftwareServiceProportion = settingRange.getMinSoftwareServiceProportion();
        BigDecimal maxSoftwareServiceProportion = settingRange.getMaxSoftwareServiceProportion();
        BigDecimal softwareServiceProportion = serviceProviderCreateDto.getSoftwareServiceProportion();
        if(softwareServiceProportion.compareTo(minSoftwareServiceProportion) < 0
                || softwareServiceProportion.compareTo(maxSoftwareServiceProportion) > 0 ){
            throw new RuntimeException();
        }

        BigDecimal minDeviceActiveProportion = settingRange.getMinDeviceActiveProportion();
        BigDecimal maxDeviceActiveProportion = settingRange.getMaxDeviceActiveProportion();
        BigDecimal deviceActiveProportion = serviceProviderCreateDto.getDeviceActiveProportion();
        if(deviceActiveProportion.compareTo(minDeviceActiveProportion) < 0
                || deviceActiveProportion.compareTo(maxDeviceActiveProportion) > 0 ){
            throw new RuntimeException();
        }

        //新增服务商
        Long parentEntId = enterpriseByEntId.getEntId();
        String entName = serviceProviderCreateDto.getEntName();
        long entId = IdUtil.getSnowflakeNextId();
        long accountManagerId = IdUtil.getSnowflakeNextId();
        LocalDateTime utcNow = LocalDateTime.now(ZoneOffset.UTC);
        Instant instant = utcNow.atZone(ZoneOffset.UTC).toInstant();
        Date date = Date.from(instant);
        int level = enterpriseByEntId.getEntLevel() + 1;
        Enterprise enterprise = Enterprise.builder()
                .entId(entId)
                .entName(entName)
                .entType(serviceProviderCreateDto.getEntType())
                .parentId(parentEntId)
                .entLevel(level)
                .parentLink(enterpriseByEntId.getParentLink() + "." + entId)
                .status(EnterpriseConstant.EntStatus.ENABLE.getCode())
                .accountManagerId(accountManagerId)
                .deleted(EnterpriseConstant.EntDelete.UNDELETE.getCode())
                .createTime(utcNow)
                .updateTime(utcNow)
                .build();
        enterpriseDao.insert(enterprise);
        //新增用户
        Employee employee = new Employee();
        BeanUtils.copyProperties(serviceProviderCreateDto,employee);
        employee.setEntId(entId);
        employee.setNickName(serviceProviderCreateDto.getAccountManager());
        employee.setEmployeeId(accountManagerId);
        employee.setStatus(0);
        employee.setCreateTime(utcNow);
        employee.setUpdateTime(utcNow);
        employeeService.insert(employee);

        /**
         *
         * 新增账户钱包
         * TODO
         * */
        //insert  冻结钱包
        //insert  可用钱包

//        //记录分账修改日志
//        Long belongServiceId = null;
//        if (level == 1){
//            belongServiceId = entId;
//        } else if(level > 1){
//            RemoteEnterprise enterprise1 =  selectTopServiceProvider(serviceProviderCreateDto.getEntId());
//            if (enterprise1 == null) {
//                LogUtil.error(CharSequenceUtil.format("无法查询到一级经销商,数据有误,请检查!,查询id为{}", serviceProviderCreateDto.getEntId()));
//            } else {
//                belongServiceId = enterprise1.getEntId();
//            }
//        }
        String detail = "";
        // 设备服务类
        ProfitSharingConfig config = toProfitSharingConfig(serviceProviderCreateDto.getDeviceServiceProportion(),
                entId, date,PackClassfyEnum.DEVICE_SERVICE);
        profitSharingConfigMapper.insert(config);
        profitSharingVersionHandle(config.getCreateTime(), config.getEntId(), entName, parentEntId, level, config.getProportion(), config.getType(),PackClassfyEnum.DEVICE_SERVICE);
        // 软件服务类
        ProfitSharingConfig config1 = toProfitSharingConfig(serviceProviderCreateDto.getSoftwareServiceProportion(),
                entId, date,PackClassfyEnum.SOFTWARE_SERVICE);
        profitSharingConfigMapper.insert(config1);
        profitSharingVersionHandle(config1.getCreateTime(), config1.getEntId(), entName, parentEntId, level, config1.getProportion(), config1.getType(),PackClassfyEnum.SOFTWARE_SERVICE);
        // 设备激活类
        ProfitSharingConfig config2 = toProfitSharingConfig(serviceProviderCreateDto.getDeviceActiveProportion(),
                entId, date,PackClassfyEnum.DEVICE_ACTIVE);
        profitSharingConfigMapper.insert(config2);
        profitSharingVersionHandle(config2.getCreateTime(), config2.getEntId(),
                entName, parentEntId, level, config2.getProportion(), config2.getType(),PackClassfyEnum.DEVICE_ACTIVE);
        detail = JSON.toJSONString(serviceProviderCreateDto);

        //log日志表
        ProfitSharingConfigLog profitSharingConfigLog = toProfitSharingConfigLog(entId, detail, ProfitSharingConstant.PROFIT_SHARING_CONFIG_CHANGE_TYPE_UPDATE, date);
        profitSharingConfigLogMapper.insert(profitSharingConfigLog);


        if (level == 1){
            // 设备服务类
            ProfitSharingConfig platformConfig = new ProfitSharingConfig();
            platformConfig.setId(IdUtil.getSnowflakeNextId());
            platformConfig.setProportion(BigDecimal.valueOf(100));
            platformConfig.setEntId(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID);
            platformConfig.setType(ProfitSharingConstant.TYPE_PLATFORM);
            platformConfig.setBelongServiceId(entId);
            platformConfig.setCreateTime(date);
            platformConfig.setUpdateTime(date);
            platformConfig.setPackClassify(PackClassfyEnum.DEVICE_SERVICE.getType());
            profitSharingConfigMapper.insert(platformConfig);
            //记录版本信息，后续分账用
            profitSharingVersionHandle(platformConfig.getCreateTime(), platformConfig.getEntId(),
                    "swd", -1L, 0, platformConfig.getProportion(), platformConfig.getType(),PackClassfyEnum.DEVICE_SERVICE);
            // 软件服务类
            ProfitSharingConfig platformConfig1 = new ProfitSharingConfig();
            platformConfig1.setId(IdUtil.getSnowflakeNextId());
//            platformConfig1.setBisUserId(ProfitSharingConstant.CONFIG_DEFAULT_BIS_USER_ID);
            platformConfig1.setProportion(BigDecimal.valueOf(100));
            platformConfig1.setEntId(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID);
            platformConfig1.setType(ProfitSharingConstant.TYPE_PLATFORM);
            platformConfig1.setBelongServiceId(entId);
            platformConfig1.setCreateTime(date);
            platformConfig1.setUpdateTime(date);
            platformConfig1.setPackClassify(PackClassfyEnum.SOFTWARE_SERVICE.getType());
            profitSharingConfigMapper.insert(platformConfig1);
            //记录版本信息，后续分账用
            profitSharingVersionHandle(platformConfig.getCreateTime(), platformConfig.getEntId(),
                    "swd", -1L, 0, platformConfig.getProportion(), platformConfig.getType(),PackClassfyEnum.SOFTWARE_SERVICE);
            // 设备激活类
            ProfitSharingConfig platformConfig2 = new ProfitSharingConfig();
            platformConfig2.setId(IdUtil.getSnowflakeNextId());
//            platformConfig2.setBisUserId(ProfitSharingConstant.CONFIG_DEFAULT_BIS_USER_ID);
            platformConfig2.setProportion(BigDecimal.valueOf(100));
            platformConfig2.setEntId(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID);
            platformConfig2.setType(ProfitSharingConstant.TYPE_PLATFORM);
            platformConfig2.setBelongServiceId(entId);
            platformConfig2.setCreateTime(date);
            platformConfig2.setUpdateTime(date);
            platformConfig2.setPackClassify(PackClassfyEnum.DEVICE_ACTIVE.getType());
            profitSharingConfigMapper.insert(platformConfig2);
            //记录版本信息，后续分账用
            profitSharingVersionHandle(platformConfig.getCreateTime(), platformConfig.getEntId(),
                    "swd", -1L, 0, platformConfig.getProportion(), platformConfig.getType(),PackClassfyEnum.DEVICE_ACTIVE);
        }
        ServiceProviderAddUserVo serviceProviderAddVo = new ServiceProviderAddUserVo();
        serviceProviderAddVo.setUserName(serviceProviderCreateDto.getUserName());
        serviceProviderAddVo.setPassword(serviceProviderCreateDto.getPassword());
        return serviceProviderAddVo;
    }

    @Override
    public ServiceProviderInfoVo selectServiceProvider(TokenUser tokenUser, Long entId) {
        if (entId == null){
            throw new NullPointerException();
        }
        ServiceProviderInfoVo serviceProviderInfoVo = new ServiceProviderInfoVo();
        //企业组织信息
        Enterprise enterpriseByEntId = enterpriseDao.getEnterpriseByEntId(entId);
        if (enterpriseByEntId != null){
            checkEntAuth(tokenUser.getEntId(),enterpriseByEntId.getParentLink());
            serviceProviderInfoVo.setEntName(enterpriseByEntId.getEntName());
            serviceProviderInfoVo.setEntId(enterpriseByEntId.getEntId());
            serviceProviderInfoVo.setEntType(enterpriseByEntId.getEntType());
        }
        //管理员账号信息
        Employee employee = employeeService.selectByEmployeeId(enterpriseByEntId.getAccountManagerId());
        if (employee != null){
            serviceProviderInfoVo.setAccountManage(employee.getNickName());
            serviceProviderInfoVo.setLinkMan(employee.getLinkMan());
            serviceProviderInfoVo.setPhone(employee.getPhone());
            serviceProviderInfoVo.setEmail(employee.getEmail());
            serviceProviderInfoVo.setUserName(employee.getUserName());
            serviceProviderInfoVo.setAddress(employee.getAddress());
            serviceProviderInfoVo.setRemark(employee.getRemark());
        }
        //分润比例信息
        List<ProfitSharingConfigDTO> profitSharingConfigDTOS = profitSharingConfigMapper.selectByServiceProviderIdSaas(entId);
        for (ProfitSharingConfigDTO p : profitSharingConfigDTOS) {
            if (p.getPackClassify().equals(PackClassfyEnum.DEVICE_SERVICE.getType())){
                serviceProviderInfoVo.setDeviceServiceProportion(p.getProportion());
            }
            if (p.getPackClassify().equals(PackClassfyEnum.SOFTWARE_SERVICE.getType())){
                serviceProviderInfoVo.setSoftwareServiceProportion(p.getProportion());
            }
            if (p.getPackClassify().equals(PackClassfyEnum.DEVICE_ACTIVE.getType())){
                serviceProviderInfoVo.setDeviceActiveProportion(p.getProportion());
            }
        }

        return serviceProviderInfoVo;
    }

    @Override
    public List<BelongCustomersVo> belongCustomer(TokenUser tokenUser, Long entId) {
        authService.checkEntAuth(tokenUser, entId);
        Enterprise enterpriseOfUser = enterpriseDao.getEnterpriseByEntId(tokenUser.getEntId());
        Enterprise enterpriseByEntId = enterpriseDao.getEnterpriseByEntId(entId);
        List<Long> entIdList = StringUtil.getLongListByPoint(enterpriseByEntId.getParentLink());
        // 不返回当前用户上级
        entIdList.removeAll(StringUtil.getLongListByPoint(enterpriseOfUser.getParentLink()));
        entIdList.add(tokenUser.getEntId());
        List<Enterprise> entList = enterpriseDao.getList(entIdList);
        entList.sort(Comparator.comparingInt(Enterprise::getEntLevel));
        // 不用优化，参数可控
        List<Employee> supperAdminOfEnt = employeeService.getSupperAdminOfEnt(new HashSet<>(entIdList));
        Map<Long/* 企业id */, String/* 超管登录名 */> adminMap = supperAdminOfEnt.stream()
                .collect(Collectors.toMap(Employee::getEntId, Employee::getUserName));
        List<BelongCustomersVo> resList = new ArrayList<>(entList.size());
        for (Enterprise enterprise : entList) {
            BelongCustomersVo vo = EnterpriseConvertor.INSTANCE.toBelongCustomersVo(enterprise);
            vo.setUserName(adminMap.get(enterprise.getEntId()));
            resList.add(vo);
        }
        return resList;
    }

    @Override
    public void updatePassword(TokenUser tokenUser, EntUpdatePwDto e) {
        Enterprise enterpriseByEntId = enterpriseDao.getEnterpriseByEntId(e.getEntId());
        if (Objects.isNull(enterpriseByEntId)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        checkEntAuth(tokenUser.getEntId(),enterpriseByEntId.getParentLink());
        Employee superAdmin = employeeService.getSupperAdminOfEnt(enterpriseByEntId.getEntId());
        if (Objects.isNull(superAdmin)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        employeeService.updatePsw(superAdmin.getEmployeeId(), e.getUpdatePassword());
    }

    @Override
    @Transactional
    public ResetPasswordVo resetPassword(TokenUser tokenUser, Long entId) {
        Enterprise enterpriseByEntId = enterpriseDao.getEnterpriseByEntId(entId);
        if (Objects.isNull(enterpriseByEntId)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        checkEntAuth(tokenUser.getEntId(),enterpriseByEntId.getParentLink());
        Employee superAdmin = employeeService.getSupperAdminOfEnt(enterpriseByEntId.getEntId());
        if (Objects.isNull(superAdmin)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String newPassword = UUID.randomUUID().toString(true).substring(0, 6);
        employeeService.updatePsw(superAdmin.getEmployeeId(), MD5PasswordUtil.MD5(newPassword));
        redisService.add(RedisConstant.SAAS_TMP_INVALIDATE_TOKEN_KEY, String.valueOf(superAdmin.getEmployeeId()), RedisConstant.SAAS_TMP_INVALIDATE_TOKEN_EXPIRE_TIME);
        return new ResetPasswordVo(superAdmin.getUserName(), newPassword);
    }


    @Override
    public void resetPasswordForApi(Long id, String password) {
        employeeService.updatePsw(id, MD5PasswordUtil.MD5(password));
    }

    @Override
    public GetParentUserInfoResDto getParentUserInfoForApi() {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        Integer userType = tokenUser.getUserType();
        Long entId;
        switch (userType) {
            case UserConstant.USER_TYPE_SAAS:
                entId = tokenUser.getEntId();
                Enterprise enterprise = enterpriseDao.getById(entId);
                if (Objects.isNull(enterprise)) {
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                if (Objects.equals(enterprise.getParentId(), UserConstant.ADMIN_PARENT_ID)) {
                    return null;
                }
                entId = enterprise.getParentId();
                break;
            case UserConstant.USER_TYPE_CAR:
                CarDto carDto = carService.getByCarId(tokenUser.getUserId());
                if (Objects.isNull(carDto)) {
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                entId = carDto.getEntId();
                break;
            case UserConstant.USER_TYPE_CLIENT:
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        return enterpriseDao.getParentUserInfoForApi(entId);
    }

    @Override
    public void transferBatchForApi(String userIds, Long targetUserId) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        List<Long> userIdArray = StringUtil.getLongList(userIds);
        TransferReqDto transferReqDto = new TransferReqDto();
        transferReqDto.setNewParentId(targetUserId);
        for  (Long userId : userIdArray) {
            transferReqDto.setEntId(userId);
            enterpriseService.transfer(tokenUser, transferReqDto, false);
        }
    }

    @Override
    public List<EnterpriseDto> queryByEntName(Long entId, String condition, Integer size) {
        String parentLinkStr = enterpriseDao.getParentLink(entId);
        List<Enterprise> enterpriseList = enterpriseDao.queryByEntName(parentLinkStr, condition, size);
        return BeanUtil.copyToList(enterpriseList, EnterpriseDto.class);
    }

    @Override
    public EnterpriseDto queryByEntName(Long entId, String condition) {
        String parentLinkStr = enterpriseDao.getParentLink(entId);
        Enterprise enterprise = enterpriseDao.queryByEntNameOne(parentLinkStr, condition);
        return BeanUtil.copyProperties(enterprise, EnterpriseDto.class);
    }

    @Override
    public List<EnterpriseDto> queryChildrenByEntId(Long entId, Boolean subFlag) {
        String parentLinkStr = enterpriseDao.getParentLink(entId);
        List<Enterprise> enterpriseList;
        if(Boolean.TRUE.equals(subFlag)){
            enterpriseList = enterpriseDao.queryAllChildrenByEntId(parentLinkStr);
        } else {
            enterpriseList = enterpriseDao.queryChildrenByEntId(parentLinkStr);
        }
        return BeanUtil.copyToList(enterpriseList, EnterpriseDto.class);
    }

    @Override
    public Long countQueryChildrenByCondition(Long entId, String condition) {
        String parentLinkStr = enterpriseDao.getParentLink(entId);
        return enterpriseDao.countQueryChildrenByCondition(parentLinkStr, condition);
    }

    @Override
    public List<EmployeeEnterpriseDto> queryChildrenByCondition(Long entId, String condition, Integer pageIndex, Integer pageSize) {
        String parentLinkStr = enterpriseDao.getParentLink(entId);
        return BeanUtil.copyToList(enterpriseDao.queryChildrenByCondition(parentLinkStr, condition, (pageIndex - 1) * pageSize, pageSize), EmployeeEnterpriseDto.class);
    }

    @Override
    public List<Long> queryChildrenIdList(Long entId, Boolean subFlag, Boolean selfFlag) {
        List<Long> members;
        if (Boolean.TRUE.equals(subFlag)) {
            Enterprise enterprise = enterpriseDao.getEnterpriseByEntId(entId);
            if (enterprise == null) {
                return Collections.emptyList();
            }
            // members = redisService.members(RedisConstant.getEntAllEnterpriseKey(entId));
            members = enterpriseDao.getAllChild(enterprise.getParentLink());
            if (!Boolean.TRUE.equals(selfFlag)) {
                members.remove(entId);
            }
        } else {
            // members = redisService.members(RedisConstant.getEntSubEnterpriseKey(entId));
            members = enterpriseDao.getSubChild(entId);
            if (Boolean.TRUE.equals(selfFlag)) {
                members.add(entId);
            }
        }
        
        return members;
    }

    @Override
    public Integer countChildren(Long entId, Boolean subFlag, Boolean selfFlag) {
        Enterprise enterprise = enterpriseDao.getEnterpriseByEntId(entId);
        String parentLink = enterprise.getParentLink();
        if (selfFlag){
            return enterpriseDao.countChildren(parentLink, entId, subFlag);
        } else {
            return enterpriseDao.countChildren(parentLink, entId, subFlag) -1;
        }
    }

    @Override
    public List<EnterpriseDto> queryParentByEntId(Long entId, Boolean selfFlag) {
        LinkedList<Enterprise> list = new LinkedList<>();
        if (selfFlag) {
            Enterprise enterprise = enterpriseDao.getById(entId);
            list.add(enterprise);
        }
        LinkedList<Enterprise> enterprises = queryParentRecursive(entId, list);
        return BeanUtil.copyToList(enterprises, EnterpriseDto.class);
    }

    public LinkedList<Enterprise> queryParentRecursive(Long entId, LinkedList<Enterprise> list) {
        Enterprise parentEnterprise = enterpriseDao.getParentEnterpriseInfo(entId);
        if (Objects.isNull(parentEnterprise)) {
            return list;
        }
        list.add(parentEnterprise);
        return queryParentRecursive(parentEnterprise.getEntId(), list);
    }

    @Override
    public List<Long> queryParentEntIdByEntId(Long entId, Boolean selfFlag) {
        LinkedList<Long> list = new LinkedList<>();
        if (selfFlag) {
            list.add(entId);
        }
        return queryParentEntIdRecursive(entId, list);
    }

    public LinkedList<Long> queryParentEntIdRecursive(Long entId, LinkedList<Long> list) {
        Long parentEntId = enterpriseDao.getParentEntId(entId);
        if (Objects.isNull(parentEntId)) {
            return list;
        }
        list.add(parentEntId);
        return queryParentEntIdRecursive(parentEntId, list);
    }


    @Override
    public List<GetOwnerListResDto> getOwnerList(TokenUser tokenUser, Long carId) {
        CarDto car = carService.getByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        authService.checkDeviceAuth(tokenUser, carId);
        String parentLink = enterpriseDao.getParentLink(car.getEntId());
        if (StringUtil.isBlank(parentLink)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long entId = tokenUser.getEntId();
        if (parentLink.contains(entId+".")){
            int index = parentLink.indexOf(entId + ".");
            parentLink = parentLink.substring(index);
        }
        List<String> entIdList = Arrays.stream(parentLink.split("\\."))
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(entIdList)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<GetOwnerListResDto> result = Lists.newArrayList();
        List<GetOwnerListResDto> ownerList = enterpriseDao.getOwnerList(entIdList);
        // 顺序纠正
        for (String entIdStr : entIdList) {
            GetOwnerListResDto getOwnerListResDto = ownerList.stream().filter(item -> entIdStr.equals(item.getEntId().toString())).findFirst().orElse(null);
            if (Objects.nonNull(getOwnerListResDto))result.add(getOwnerListResDto);
        }
        return result;
    }


    @Override
    public List<Enterprise> getEnterpriseList(List<Long> entIds) {
        if (CollectionUtils.isEmpty(entIds)) {
            return new ArrayList<>();
        }
        return enterpriseDao.getList(entIds);
    }

    @Override
    public EnterpriseDto getParentEnterpriseInfo(Long entId) {
        Enterprise enterprise = enterpriseDao.getParentEnterpriseInfo(entId);
        return BeanUtil.copyProperties(enterprise, EnterpriseDto.class);
    }

    @Override
    public EnterpriseDto getParentDistributorEnterpriseInfo(Long entId) {
        Enterprise enterprise = enterpriseDao.getEnterpriseByEntId(entId);
        if (EntType.DISTRIBUTOR.getValue().equals(enterprise.getEntType())){
            return BeanUtil.copyProperties(enterprise, EnterpriseDto.class);
        } else {
            String parentLink = enterprise.getParentLink();
            String[] split = parentLink.split("\\.");
            List<Long> parentIds = Arrays.stream(split).filter(StringUtils::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
            for (int i = (parentIds.size() -1); i < parentIds.size(); i--) {
                Long parentId = parentIds.get(i);
                Enterprise parentEnterprise = enterpriseDao.getEnterpriseByEntId(parentId);
                if (EntType.DISTRIBUTOR.getValue().equals(parentEnterprise.getEntType())){
                    return BeanUtil.copyProperties(parentEnterprise, EnterpriseDto.class);
                }
            }
        }
        return BeanUtil.copyProperties(enterpriseDao.getParentEnterpriseInfo(entId), EnterpriseDto.class);
    }

    @Override
    public ResDto getParentEnt(TokenUser tokenUser, Long entId) {
        Integer userType = tokenUser.getUserType();
        switch (userType) {
            case UserConstant.USER_TYPE_SAAS:
            case UserConstant.USER_TYPE_EMAIL:
                if (Objects.isNull(entId)) {
                    entId = tokenUser.getEntId();
                }
                Enterprise enterprise = enterpriseDao.getById(entId);
                if (Objects.isNull(enterprise)) {
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                entId = enterprise.getParentId().equals(new Long(-1))?enterprise.getEntId():enterprise.getParentId();
                break;
            case UserConstant.USER_TYPE_CAR:
                CarDto carDto = carService.getByCarId(tokenUser.getUserId());
                if (Objects.isNull(carDto)) {
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                entId = carDto.getEntId();
                break;
            case UserConstant.USER_TYPE_CLIENT:
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return get(entId);
    }

    @Override
    public ResDto getParentDistributorEnt(TokenUser tokenUser, Long entId) {
        Integer userType = tokenUser.getUserType();
        switch (userType) {
            case UserConstant.USER_TYPE_SAAS:
                if (Objects.isNull(entId)) {
                    entId = tokenUser.getEntId();
                }
                break;
            case UserConstant.USER_TYPE_CAR:
                CarDto carDto = carService.getByCarId(tokenUser.getUserId());
                if (Objects.isNull(carDto)) {
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                entId = carDto.getEntId();
                break;
            case UserConstant.USER_TYPE_CLIENT:
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return getV2(entId);
    }

    @Override
    public CustomerOverviewVo getBaseSub(TokenUser user, Long targetEntId) {
        if (Objects.equals(user.getUserType(), UserConstant.USER_TYPE_CAR)) { // 单车
            CustomerOverviewVo customerOverviewVo = new CustomerOverviewVo();
            customerOverviewVo.setSubCount(0);
            customerOverviewVo.setDirectSubCount(0);
            customerOverviewVo.setIncreaseCountThisMonth(0);
            return customerOverviewVo;
        } else if (Objects.equals(user.getUserType(), UserConstant.USER_TYPE_SAAS)) { // Saas用户
            Long entId = Objects.isNull(targetEntId) ? user.getEntId() : targetEntId;

            // 从缓存获取数据
            String cacheKey = RedisConstant.CUSTOMER_OVERVIEW_KEY + entId;
            String cachedOverviewJson = redisService.get(cacheKey);
            if (StringUtils.isNotBlank(cachedOverviewJson)) {
                CustomerOverviewVo customerOverviewVo = JSON.parseObject(cachedOverviewJson, CustomerOverviewVo.class);
                String entIdKey = RedisConstant.getSassEntTreeKey(entId);
                String entIdKeyString = redisService.get(entIdKey, entId.toString());
                if (StringUtils.isNotBlank(entIdKeyString)){
                    EnterpriseTreeResDto entIdKeyDto = JSON.parseObject(entIdKeyString, EnterpriseTreeResDto.class);
                    customerOverviewVo.setDirectSubCount(entIdKeyDto.getSubCount());
                }
                return customerOverviewVo;
            }
            Enterprise root = enterpriseDao.getById(entId);
            String parentLink = root.getParentLink();
            Integer subCount = countEnterpriseChildByUser(parentLink, entId,true);
            String firstDay = DateTimeUtil.getNowMonthFD();
            CustomerOverviewVo customerOverviewVo = new CustomerOverviewVo();
            customerOverviewVo.setSubCount(subCount);
            String entIdKey = RedisConstant.getSassEntTreeKey(entId);
            String entIdKeyString = redisService.get(entIdKey, entId.toString());
            if (StringUtils.isNotBlank(entIdKeyString)){
                EnterpriseTreeResDto entIdKeyDto = JSON.parseObject(entIdKeyString, EnterpriseTreeResDto.class);
                customerOverviewVo.setDirectSubCount(entIdKeyDto.getSubCount());
            } else {
                customerOverviewVo.setDirectSubCount(0);
            }
            Integer increaseCountThisMonth = countIncreaseCountThisMonth(entId, firstDay, parentLink, true);
            customerOverviewVo.setIncreaseCountThisMonth(increaseCountThisMonth);

            // 将结果缓存1小时
            redisService.add(cacheKey, JSON.toJSONString(customerOverviewVo), RedisConstant.REDIS_EXPIRE_1_HOURS);
            return customerOverviewVo;
        } else { // C端用户暂不支持
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private Integer countIncreaseCountThisMonth(Long entId, String firstDay, String parentLink, Boolean subFlag) {
        return enterpriseDao.countIncreaseCountThisMonth(entId, firstDay, parentLink, subFlag);
    }


    @Override
    public List<Long> getALlEntId() {
        return enterpriseDao.getALlEntId();
    }

    @Override
    public List<ObjectDto> getAllObjectDto() {
        return enterpriseDao.getAllObjectDto();
    }

    @Override
    public List<Long> getByAccountManagerId(Long employeeId) {
        List<Enterprise> result = enterpriseDao.getByAccountManagerId(employeeId);
        return result.stream().map(Enterprise::getEntId).collect(Collectors.toList());
    }

    @Override
    public List<Enterprise> getEntIdAfterId(Long lastEntId, Integer batchSize) {
        return enterpriseDao.getEntIdAfterId(lastEntId, batchSize);
    }

    @Override
    public List<Long> filterSubEnt(Long entId, List<Long> entIdList) {
        entIdList.remove(entId);
        return enterpriseDao.filterSubEnt(entId, entIdList);
    }

    @Override
    public void updateImageUrl(Long entId, String url) {
        enterpriseDao.updateImageUrl(entId, url);
    }

    /**
     *
     *
     * @param user
     * @param entId
     * @param isSelf
     * @param expirTimeStatus   到期时间:已过期（1）、7天内到期（2）、30天内到期（3）、全部（4）。默认显示：已过期；
     * @param expirStatus   到期类型:全部(1)、用户到期(2)、平台到期(3)。默认显示：全部
     * @return
     */
    @Override
    public List<EnterpriseTreeResDto> getEnterpriseTree(TokenUser user, Long entId, Boolean isSelf, Integer expirTimeStatus, Integer expirStatus) {
        entId = entId == null ? user.getEntId() : entId;
        authService.checkEntAuth(user, entId);
        // 构造返回参数
        EnterpriseTreeResDto enterpriseTreeResDto;
        
        // 性能压测后考虑是否需要增加定时缓存
        Map<String, String> allSubMap = redisService.getAll(RedisConstant.getSassEntTreeKey(entId));
        if (!CollectionUtils.isEmpty(allSubMap)) {
            // 获取自身
            enterpriseTreeResDto = JSON.parseObject(allSubMap.get(entId.toString()), EnterpriseTreeResDto.class);
            if (isSelf) {
                return Collections.singletonList(enterpriseTreeResDto);
            }
            // 如果不是找自己，则返回下级
            allSubMap.remove(entId.toString());
            // 如果redis查到结果，则构造返参
            if (allSubMap.isEmpty()) {
                return Collections.emptyList();
            }
            List<EnterpriseTreeResDto> subList = new ArrayList<>(allSubMap.size());
            allSubMap.forEach((k, v) -> subList.add(JSON.parseObject(v, EnterpriseTreeResDto.class)));
            Collections.sort(subList, Comparator.comparing(EnterpriseTreeResDto::getEntName));
            return subList;
        }
        return getEnterpriseTreeResDto(enterpriseDao.getEnterpriseByEntId(entId), isSelf);
    }

    private List<EnterpriseTreeResDto> getEnterpriseTreeResDto(Enterprise targetEnt, Boolean isSelf) {
        // 查询所有下级客户数据
        List<Enterprise> enterpriseList = enterpriseDao.getAllSubEntByParentLink(targetEnt.getParentLink());
//        Enterprise root = getRootEnterprise(enterpriseList);
        Enterprise root = targetEnt;
        Map<Long, EnterpriseDeviceCountResDto> enterpriseDeviceCount = getEnterpriseDeviceCount(enterpriseList, true);
        
        List<EnterpriseTreeResDto> enterpriseTreeResDtoList = EnterpriseConvertor.INSTANCE.toEnterpriseTreeResDtoList(enterpriseList);

        EnterpriseTreeResDto enterpriseTreeResDto = EnterpriseTreeResDto.asTree(enterpriseTreeResDtoList, root.getParentId());
        // 计算下级的设备数量
        enterpriseTreeResDto.setAndSumDeviceCount(enterpriseDeviceCount);
        enterpriseTreeResDto.calSubCount();

        // 去除下下级，并填充是否含有下级的标记
        List<EnterpriseTreeResDto> subList = enterpriseTreeResDto.getSubList();
        enterpriseTreeResDto.setHasChild(!CollectionUtils.isEmpty(subList));
        if (!CollectionUtils.isEmpty(subList)){
            subList.forEach(sub -> {
                sub.setHasChild(!CollectionUtils.isEmpty(sub.getSubList()));
                sub.setSubList(null);
            });
        }
//        this.setUserName(enterpriseTreeResDto);

        this.saveRedisCache(enterpriseTreeResDto);
        // 查询本级则不返回下级
        if (isSelf) {
            enterpriseTreeResDto.setSubList(null);
            return Collections.singletonList(enterpriseTreeResDto);
        }
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(subList)){
            subList.sort(Comparator.comparing(EnterpriseTreeResDto::getEntName));
        }
        // 只返回了子类
        return subList;
    }

    /**
     * 统计根节点本层级和下级用户数和设备数
     * @param rootEntId
     * @param refreshEntIdList 需要刷新的组织id列表
     */
    @Override
    public void countAllChildrenDeviceByEntId(Long rootEntId, List<Long> refreshEntIdList, Boolean needRefreshDeviceCount){
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(refreshEntIdList)){
            try {
                Boolean lock = redissonUtils.tryLockWithDog(RedisConstant.CHILDREN_STRUCT_LOCK);
                if (!lock) {
                    log.warn("组织结构锁被占用，请稍后再试,rootEntId:[{}], refreshEntIdList:[{}], needRefreshDeviceCount:[{}]", rootEntId, refreshEntIdList, needRefreshDeviceCount);
                    return;
                }
                this.doCountAllChildrenDeviceByEntId(rootEntId, refreshEntIdList, needRefreshDeviceCount);
            } catch (Exception e){
                log.error("组织树刷新失败，rootEntId:[{}], refreshEntIdList:[{}], needRefreshDeviceCount:[{}]", rootEntId, refreshEntIdList, needRefreshDeviceCount, e);
            } finally {
                redissonUtils.unlock(RedisConstant.CHILDREN_STRUCT_LOCK);
            }
        } else {
            this.doCountAllChildrenDeviceByEntId(rootEntId, refreshEntIdList, needRefreshDeviceCount);
        }
    };

    private void doCountAllChildrenDeviceByEntId(Long rootEntId, List<Long> refreshEntIdList, Boolean needRefreshDeviceCount){
        Enterprise root = enterpriseDao.getEnterpriseByEntId(rootEntId);
        String parentLink = root.getParentLink();
        // 查询所有下级客户数据
        List<Enterprise> enterpriseList = Lists.newArrayList();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(refreshEntIdList)){
            List<Enterprise> list = enterpriseDao.getList(refreshEntIdList);
            Integer maxLevelEnterprise = list.stream()
                    .max(Comparator.comparing(Enterprise::getEntLevel))
                    .map(Enterprise::getEntLevel)
                    .orElse(-3);
            enterpriseList = enterpriseDao.getAllSubBaseEntByParentLink(parentLink, maxLevelEnterprise+1);
        } else {
            // 查询所有下级客户数据
            enterpriseList = enterpriseDao.getAllSubBaseEntByParentLink(parentLink, null);
        }
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(enterpriseList)){
            log.warn("没有下级组织数据，请检查组织结构数据，rootEntId:[{}], refreshEntIdList:[{}], needRefreshDeviceCount:[{}]", rootEntId, refreshEntIdList, needRefreshDeviceCount);
            return;
        }
        Map<Long, EnterpriseDeviceCountResDto> enterpriseDeviceCount = getEnterpriseDeviceCount(enterpriseList, needRefreshDeviceCount);
        List<EnterpriseTreeResDto> enterpriseTreeResDtoList = EnterpriseConvertor.INSTANCE.toEnterpriseTreeResDtoList(enterpriseList);

        EnterpriseTreeResDto enterpriseTreeResDto = EnterpriseTreeResDto.asTree(enterpriseTreeResDtoList, root.getParentId());
        // 计算下级的设备数量
        enterpriseTreeResDto.setAndSumDeviceCount(enterpriseDeviceCount);
        // 计算下级用户数
        enterpriseTreeResDto.calSubCount();
        // 递归设置 setHasChild
        enterpriseTreeResDto.setSubHasChild();
        // 设置缓存
        Map<String, String> oldChildStructCache = Maps.newHashMap();
        if (!needRefreshDeviceCount){
            oldChildStructCache = getOldChildStructCache(enterpriseTreeResDto.getEntId(), refreshEntIdList);
        }
        enterpriseTreeResDto.setSubCache(redisService, refreshEntIdList, needRefreshDeviceCount, oldChildStructCache);
    }

    private Map<String, String> getOldChildStructCache(Long entId, List<Long> refreshEntIdList) {
        Map<String, String> oldChildStructCache = Maps.newHashMap();
        for (Long refreshEntId : refreshEntIdList) {
            Map<String, String> temp = redisService.getAll(RedisConstant.getSassEntTreeKey(refreshEntId));
            if (MapUtils.isNotEmpty(temp)){
                oldChildStructCache.putAll(temp);
            } else {
                // 新建客户的场景
                EnterpriseTreeResDto enterpriseTreeResDto = new EnterpriseTreeResDto();
                enterpriseTreeResDto.setEntId(refreshEntId);
                initEnterpriseTreeResDto(enterpriseTreeResDto);
                oldChildStructCache.put(refreshEntId.toString(), JSON.toJSONString(enterpriseTreeResDto));
            }
        }
        Map<String, String> temp = redisService.getAll(RedisConstant.getSassEntTreeKey(entId));
        if (MapUtils.isNotEmpty(temp)){
            oldChildStructCache.putAll(temp);
        }
        return oldChildStructCache;
    }

    /**
     * 统计所有子组织设备数
     * @param parentLink
     * @param createTime
     */
    @Override
    public Long countAllChildrenDeviceByCreateTime(String parentLink, String createTime){
        return enterpriseDao.countAllChildrenDeviceByCreateTime(parentLink, createTime);
    };

    private void initEnterpriseTreeResDto(EnterpriseTreeResDto enterpriseTreeResDto) {
        Enterprise enterpriseByEntId = enterpriseDao.getEnterpriseByEntId(enterpriseTreeResDto.getEntId());
        enterpriseTreeResDto.setEntType(enterpriseByEntId.getEntType());
        enterpriseTreeResDto.setEntName(enterpriseByEntId.getEntName());
        enterpriseTreeResDto.setParentId(enterpriseByEntId.getParentId());
        enterpriseTreeResDto.setEntLevel(enterpriseByEntId.getEntLevel());
        enterpriseTreeResDto.setParentLink(enterpriseByEntId.getParentLink());
        enterpriseTreeResDto.setStatus(enterpriseByEntId.getStatus());
        enterpriseTreeResDto.setHasChild(false);
        enterpriseTreeResDto.setDeviceCount(0);
        enterpriseTreeResDto.setVideoDeviceCount(0);
        enterpriseTreeResDto.setAllDeviceCount(0);
        enterpriseTreeResDto.setAllVideoDeviceCount(0);
        enterpriseTreeResDto.setCustomExpireDeviceCount(0);
        enterpriseTreeResDto.setCustom7DayExpireDeviceCount(0);
        enterpriseTreeResDto.setCustom30DayExpireDeviceCount(0);
        enterpriseTreeResDto.setServiceExpireDeviceCount(0);
        enterpriseTreeResDto.setService7DayExpireDeviceCount(0);
        enterpriseTreeResDto.setService30DayExpireDeviceCount(0);
        enterpriseTreeResDto.setAllExpireDeviceCount(0);
        enterpriseTreeResDto.setAll7DayExpireDeviceCount(0);
        enterpriseTreeResDto.setAll30DayExpireDeviceCount(0);
        enterpriseTreeResDto.setCustomExpireDeviceCountSub(0);
        enterpriseTreeResDto.setCustom7DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setCustom30DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setServiceExpireDeviceCountSub(0);
        enterpriseTreeResDto.setService7DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setService30DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setAllExpireDeviceCountSub(0);
        enterpriseTreeResDto.setAll7DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setAll30DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setSubDistributorCount(0);
        enterpriseTreeResDto.setSubServiceProviderCount(0);
        enterpriseTreeResDto.setSubGovernmentEnterpriseCount(0);
        enterpriseTreeResDto.setSubCount(0);
    }

    private void saveRedisCache(EnterpriseTreeResDto enterpriseTreeResDto) {
        List<EnterpriseTreeResDto> subList = enterpriseTreeResDto.getSubList();
        Map<String, String> map = new HashMap<>();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(subList)) {
            map = subList.parallelStream().collect(Collectors.toMap(enter -> enter.getEntId().toString(), JSON::toJSONString, (oldValue, newValue) -> newValue));
        }
        EnterpriseTreeResDto enterpriseTreeResDtoCache = new EnterpriseTreeResDto();
        BeanUtils.copyProperties(enterpriseTreeResDto, enterpriseTreeResDtoCache);
        enterpriseTreeResDtoCache.setSubList(null);
        map.put(enterpriseTreeResDto.getEntId().toString(), JSON.toJSONString(enterpriseTreeResDtoCache));
        // 储存redis缓存，缓存时间一小时
        redisService.setAll(RedisConstant.getSassEntTreeKey(enterpriseTreeResDto.getEntId()), map);
    }
    
    @Override
    public void refreshEntSubCache(List<Long> entIdList) {
        if (CollectionUtils.isEmpty(entIdList)) {
            return;
        }
        List<Enterprise> enterpriseList = enterpriseDao.getEnterpriseByParentIdList(entIdList);
        if (CollectionUtils.isEmpty(enterpriseList)) {
            return;
        }
        Map<Long/* entId */, List<Long>/* 直属entId列表 */> entSubMap = new HashMap<>();
        for (Enterprise enterprise : enterpriseList) {
            entSubMap.computeIfAbsent(enterprise.getParentId(), (ignore) -> new ArrayList<>())
                    .add(enterprise.getEntId());
        }
        for (Long entId : entIdList) {
            entSubMap.putIfAbsent(entId, Collections.emptyList());
        }
        refreshEntSub(entSubMap);
    }

    private void refreshEntSub(Map<Long, List<Long>> entSubMap) {
        sResetPipeline(entSubMap, RedisConstant::getEntSubEnterpriseKey);
    }

    @Override
    public void refreshEntAllCache(List<Long> entIdList) {
        if (CollectionUtils.isEmpty(entIdList)) {
            return;
        }
        for (Long entId : entIdList) {
            Set<String> subEntIds = redisService.members(RedisConstant.getEntSubEnterpriseKey(entId));
            if (CollectionUtils.isEmpty(subEntIds)) {
                redisService.del(RedisConstant.getEntAllEnterpriseKey(entId));
                continue;
            }
            sResetAndMergePipeline(entId, subEntIds);
        }
    }

    private void sResetAndMergePipeline(Long entId, Set<String> subEntIds) {
        List<String> mergeKeyList = subEntIds.stream()
                .map(Long::parseLong)
                .map(RedisConstant::getEntAllEnterpriseKey)
                .collect(Collectors.toList());
        mergeKeyList.add(RedisConstant.getEntSubEnterpriseKey(entId));
        redisService.sResetAndMergePipeline(RedisConstant.getEntAllEnterpriseKey(entId), mergeKeyList);
    }

    @Override
    public Integer getMaxEntLevel() {
        return enterpriseDao.getMaxEntLevel();
    }

    @Override
    public List<Long> getEntIdOfEntLevel(Integer entLevel) {
        return enterpriseDao.getEntIdOfEntLevel(entLevel);
    }

    @Override
    public List<Enterprise> getEnterpriseByEntType(Integer entType) {
        return enterpriseDao.getEnterpriseByEntType(entType);
    }

    @Override
    public List<RemoteEnterprise> getEntList(int pageIndex, int pageSize) {
        return enterpriseDao.getEntList((pageIndex - 1) * pageSize, pageSize);
    }

    @Override
    public List<Long> getEntIdListParentLink(Long entId) {
        String entParentLink = enterpriseDao.getParentLink(entId);
        if (StringUtil.isBlank(entParentLink)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return Arrays.stream(entParentLink.split("\\."))
                .filter(StringUtils::isNotBlank)
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Long> getAdminAndBizUserIds(Map<String, Object> map) {
        return enterpriseDao.getAdminAndBizUserIds(map);
    }


    @Override
    public InformationCard getServiceInformation(Long entId, String appRemark, String pcRemark) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        ResDto parentEnt = this.getParentEnt(tokenUser,entId);
        InformationCard informationCard = new InformationCard();
        informationCard.setServiceName(parentEnt.getEntName());
        informationCard.setLinkName(parentEnt.getLinkMan());
        informationCard.setTel(parentEnt.getPhone());
        informationCard.setAddress(parentEnt.getAddress());
        informationCard.setAppRemark(languageTransService.translate(TranslationTypeEnum.ERROR, Integer.valueOf(appRemark), tokenUser.getLang()));
        informationCard.setPcRemark(languageTransService.translate(TranslationTypeEnum.ERROR, Integer.valueOf(pcRemark), tokenUser.getLang()));

        return informationCard;
    }
    
    @Override
    public List<RemoteEntResDto> getAllParentEnt(Long entId) {
        Enterprise enterprise = this.getEnterpriseByEntId(entId);
        if (enterprise == null) {
            return new ArrayList<>();
        }
        String[] parentEntIds = enterprise.getParentLink().split("\\.");
        List<Enterprise> enterpriseList = this.getEnterpriseList(Arrays.stream(parentEntIds).map(Long::parseLong).collect(Collectors.toList()));
        return enterpriseList.stream().map(EnterpriseConvertor.INSTANCE::toRemoteEntResDto).collect(Collectors.toList());
//        return enterpriseList.stream().map(enter -> BeanUtil.copyProperties(enter, RemoteEntResDto.class)).collect(Collectors.toList());
    }
    
    @Override
    public Boolean isSwdAdmin(Long entId) {
        // Enterprise enterprise = enterpriseDao.getEnterpriseByEntId(entId);
        return entId == 1;
    }
    
    @Override
    public String getIndexParentLinkStr(Long entId) {
        return enterpriseDao.getIndexParentLinkStr(entId);
    }

    public List<Long> buildReversePath(Long entId) {
        String parentLink = enterpriseService.getIndexParentLinkStr(entId);

        List<Long> path = new ArrayList<>();

        // 如果有父级链接，则解析并添加父级企业ID
        if (StringUtils.isNotBlank(parentLink)) {
            String[] parentIds = parentLink.split("\\.");
            for (int i = parentIds.length - 1; i >= 0; i--) {
                path.add(Long.valueOf(parentIds[i]));
            }
        }

        return path;
    }

    private void sResetPipeline(Map<Long, List<Long>> longListMap, Function<Long, String> keyFunc) {
        Map<String, List<String>> map = new HashMap<>(longListMap.size());
        for (Map.Entry<Long, List<Long>> entry : longListMap.entrySet()) {
            List<String> list = entry.getValue().stream().map(Objects::toString).collect(Collectors.toList());
            map.put(keyFunc.apply(entry.getKey()), list);
        }
        redisService.sResetPipeline(map);
    }

    private static Enterprise getRootEnterprise(List<Enterprise> enterpriseList) {
        Enterprise root = enterpriseList.stream()
                .min(Comparator.comparing(Enterprise::getEntLevel))
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        return root;
    }

    private ProfitSharingConfigLog toProfitSharingConfigLog(Long serviceProviderId, String detail, int type, Date date) {
        ProfitSharingConfigLog log = new ProfitSharingConfigLog();
        log.setId(IdUtil.getSnowflakeNextId());
        log.setEntId(serviceProviderId);
        log.setType(type);
        log.setUpdateTime(date);
        log.setCreateTime(date);
        log.setDetail(detail);
        return log;
    }

    private void profitSharingVersionHandle(Date date, Long serviceProviderId, String serviceProviderName, Long parentServiceProviderId,
                                            int level,  BigDecimal proportion, int type,PackClassfyEnum packClassifyEnum) {
        ProfitSharingConfigVersion version = new ProfitSharingConfigVersion();
        version.setId(IdUtil.getSnowflakeNextId());
        version.setType(type);
        version.setLevel(level);
        version.setEntId(serviceProviderId);
        version.setEntName(serviceProviderName);
        version.setParentEntId(parentServiceProviderId);
        version.setProportion(proportion);
        version.setPackClassify(packClassifyEnum.getType());
        version.setCreateTime(date);
        version.setUpdateTime(date);
        profitSharingConfigVersionMapper.insert(version);
    }

    private void selectAllParentService(long id, List<Enterprise> output) {
        Enterprise enterpriseByEntId = enterpriseDao.getEnterpriseByEntId(id);
        if (enterpriseByEntId != null && enterpriseByEntId.getEntLevel() > 0) {
            output.add(enterpriseByEntId);
            selectAllParentService(enterpriseByEntId.getParentId(), output);
        }
    }

    private ProfitSharingConfig toProfitSharingConfig(BigDecimal proportion, long serviceProviderId, Date date, PackClassfyEnum packClassifyEnum) {
        ProfitSharingConfig config = new ProfitSharingConfig();
        config.setId(IdUtil.getSnowflakeNextId());
        config.setProportion(proportion);
        config.setEntId(serviceProviderId);
        config.setType(ProfitSharingConstant.TYPE_SERVICE);
        config.setPackClassify(packClassifyEnum.getType());
        config.setCreateTime(date);
        config.setUpdateTime(date);
        return config;
    }

    private ProfitSharingSettingDTO settingRangeHandlerByAdd(Enterprise enterpriseParent,Enterprise currencyEnterprise,Boolean b){
        ProfitSharingSettingDTO dto = new ProfitSharingSettingDTO();
        dto.setType(ProfitSharingConstant.TYPE_SERVICE);
//        dto.setBisUserId(targetUserId);
        // 上级服务商的配置
        List<ProfitSharingConfigDTO> profitSharingConfigDTO = profitSharingConfigService.selectConfigsByServiceProviderIdSaas(enterpriseParent.getEntId());
        fillMaxConfigVal(enterpriseParent,profitSharingConfigDTO, dto);
        if (b){
            List<Enterprise> enterpriseChild = enterpriseDao.getEnterpriseByParent(currencyEnterprise.getEntId());
            List<ServiceProviderDTO> childrenServiceProvider = new ArrayList<>();
            if (enterpriseChild != null){
                for (Enterprise e : enterpriseChild) {
                    ServiceProviderDTO serviceProviderDTO = new ServiceProviderDTO();
                    serviceProviderDTO.setId(e.getEntId());
                    childrenServiceProvider.add(serviceProviderDTO);
                }
                fillMixConfigVal(childrenServiceProvider,dto);
            }else {
                fillMixConfigVal(Collections.emptyList(),dto);
            }
        }
        if (!b){
            fillMixConfigVal(Collections.emptyList(),dto);
        }

        return dto;
    }

    private void fillMaxConfigVal(Enterprise enterpriseParent,List<ProfitSharingConfigDTO> profitSharingConfigDTO, ProfitSharingSettingDTO dto) {
        if(enterpriseParent.getEntLevel() == 0 ){
            dto.setMaxProportion(BigDecimal.valueOf(100));
            dto.setMaxDeviceServiceProportion(BigDecimal.valueOf(100));
            dto.setMaxSoftwareServiceProportion(BigDecimal.valueOf(100));
            dto.setMaxDeviceActiveProportion(BigDecimal.valueOf(100));
            return;
        }
        for (ProfitSharingConfigDTO sharingConfigDTO : profitSharingConfigDTO) {
            Integer packClassify = sharingConfigDTO.getPackClassify();
            if (Objects.equals(PackClassfyEnum.OTHER.getType(), packClassify)) {
                dto.setMaxProportion(sharingConfigDTO.getProportion());
            }
            if (Objects.equals(PackClassfyEnum.DEVICE_SERVICE.getType(), packClassify)) {
                dto.setMaxDeviceServiceProportion(sharingConfigDTO.getProportion());
            }
            if (Objects.equals(PackClassfyEnum.SOFTWARE_SERVICE.getType(), packClassify)) {
                dto.setMaxSoftwareServiceProportion(sharingConfigDTO.getProportion());
            }
            if (Objects.equals(PackClassfyEnum.DEVICE_ACTIVE.getType(), packClassify)) {
                dto.setMaxDeviceActiveProportion(sharingConfigDTO.getProportion());
            }
        }
    }

    private void fillMixConfigVal(List<ServiceProviderDTO> childrenServiceProvider, ProfitSharingSettingDTO dto) {
        if (CollUtil.isEmpty(childrenServiceProvider)) {
            dto.setMinProportion(BigDecimal.ZERO);
            dto.setMinDeviceServiceProportion(BigDecimal.ZERO);
            dto.setMinDeviceActiveProportion(BigDecimal.ZERO);
            dto.setMinSoftwareServiceProportion(BigDecimal.ZERO);
            return;
        }
        List<Long> ids = new ArrayList<>();
        childrenServiceProvider.forEach(e -> {
            ids.add(e.getId());
        });
        List<ProfitSharingConfigDTO> profitSharingConfigDTOS = profitSharingConfigService.selectConfigsByServiceProviderIdsSaas(ids);
        Map<Integer,BigDecimal> classfyValMap = new HashMap<>();
        classfyValMap.put(PackClassfyEnum.DEVICE_SERVICE.getType(),BigDecimal.ZERO);
        classfyValMap.put(PackClassfyEnum.SOFTWARE_SERVICE.getType(),BigDecimal.ZERO);
        classfyValMap.put(PackClassfyEnum.DEVICE_ACTIVE.getType(),BigDecimal.ZERO);
        classfyValMap.put(PackClassfyEnum.OTHER.getType(),BigDecimal.ZERO);
        //循环获取子类配置中最大的
        for (ProfitSharingConfigDTO sharingConfigDTO : profitSharingConfigDTOS) {
            BigDecimal bigDecimal = classfyValMap.get(sharingConfigDTO.getPackClassify());
            if(sharingConfigDTO.getProportion().compareTo(bigDecimal)>0){
                classfyValMap.put(sharingConfigDTO.getPackClassify(),sharingConfigDTO.getProportion());
            }
        }
        dto.setMinProportion(classfyValMap.get(PackClassfyEnum.OTHER.getType()));
        dto.setMinDeviceServiceProportion(classfyValMap.get(PackClassfyEnum.DEVICE_SERVICE.getType()));
        dto.setMinDeviceActiveProportion(classfyValMap.get(PackClassfyEnum.DEVICE_ACTIVE.getType()));
        dto.setMinSoftwareServiceProportion(classfyValMap.get(PackClassfyEnum.SOFTWARE_SERVICE.getType()));
    }

    public void cleanToken(Long entId){
        // 清空所有登录的用户token  先通过企业id 找到 用户list  循环删除redis用户token
        List<Employee> employeeList = employeeService.getByEntId(entId);
        for (Employee employee : employeeList) {
            // TODO 清空在线token

        }
    }

    public void checkEntAuth(Long tokenUserEntId, String parentLink){
        List<Long> longListByPoint = StringUtil.getLongListByPoint(parentLink);
        if (!longListByPoint.contains(tokenUserEntId)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
    }

    public boolean isChildOfTargetEntId(Long targetEntId, Enterprise enterprise) {
        if (Objects.equals(targetEntId, enterprise.getEntId())) {
            return false;
        }
        List<Long> longListByPoint = StringUtil.getLongListByPoint(enterprise.getParentLink());
        return longListByPoint.contains(targetEntId);
    }

    @Override
    public Boolean hasChild(Long targetEntId) {
        return enterpriseDao.hasSub(targetEntId) > 0;
    }
    
    @Override
    public List<EnterpriseJoin> getAllEnterpriseJoin() {
        return enterpriseDao.getAllEnterpriseJoin();
    }

    @Override
    public List<RemoteUserCountForSaleArchive> getUserCountList() {
        return enterpriseDao.getUserCountList();
    }
    
    @Override
    public List<RemoteUserResDto> getByParentId(TokenUser tokenUser, Long parentId) {
        List<Enterprise> enterpriseList = enterpriseDao.getEnterpriseByParent(parentId);
        if (CollectionUtils.isEmpty(enterpriseList)) {
            return Collections.emptyList();
        }
        Map<Long, Enterprise> enterMap = enterpriseList.stream().collect(Collectors.toMap(Enterprise::getEntId, enterprise -> enterprise));
        // 不需要优化，参数可控
        List<Employee> employeeList = employeeService.getSupperAdminOfEnt(enterMap.keySet());
        return employeeList.stream().map(employee -> {
            RemoteUserResDto user = com.swd.ljdw.user.util.BeanUtil.copyToEntity(employee, RemoteUserResDto.class);
            Enterprise enterprise = enterMap.get(employee.getEntId());
            user.setUserType(UserConstant.USER_TYPE_SAAS);
            user.setUserId(enterprise.getEntId());
            user.setParentLink(enterprise.getParentLink());
            user.setParentId(parentId);
            user.setPassword(null);
            /*设置时区毫秒数*/
            user.setTimeZoneSecond(tokenUser.getTimeZone());
            user.setClientType(String.valueOf(tokenUser.getClientType()));
            /*设置客户端语言*/
            user.setLang(tokenUser.getLang());
            return user;
        }).collect(Collectors.toList());
    }

    public List<RemoteTreeUser> getChildStructureApi(TokenUser tokenUser, Long targetEntId){
        Long entId = tokenUser.getEntId();
        /*权限判断*/
        if (targetEntId != null) {
            authService.checkEntAuth(tokenUser, targetEntId);
        }
        List<RemoteTreeUser> treeUsers = new ArrayList<>();
        /*目标用户id为空，获取当前用户信息*/
        if (targetEntId == null) {
            targetEntId = entId;
            /*查询用户信息*/
            User user = userService.getByEntId(targetEntId);
            /*用户信息*/
            RemoteTreeUser treeUser = new RemoteTreeUser(
                    user.getUserId(), user.getParentId(), user.getUserType(),
                    user.getName(), Boolean.FALSE,  0, 0,user.getUserName());

            Long totalNum = enterpriseDao.countQueryChildrenByCondition(user.getParentLink(), null);
            Long underNum = enterpriseDao.countDirectChildNum(user.getParentId());
            /* 根据数据类型设置数量 */
            treeUser.setUnderNum(Objects.nonNull(underNum) && underNum > 0? underNum.intValue():  0);
            treeUser.setTotalNum(Objects.nonNull(totalNum) && totalNum > 0? totalNum.intValue():  0);
            treeUser.setHasChild(Objects.nonNull(totalNum) && totalNum > 0);
            treeUsers.add(treeUser);
        } else {
            // 查询直属用户信息
            List<User> users = userService.getByParentId(targetEntId);
//            List<EnterpriseTreeResDto> enterpriseTree = this.getEnterpriseTree(tokenUser, targetEntId, true);
            // 循环处理用户信息
            for (User user : users) {
//                Group group = groupMap.get(user.getUserId()) == null ? new Group() : groupMap.get(user.getUserId());
                RemoteTreeUser treeUser = new RemoteTreeUser(
                        user.getUserId(), user.getParentId(), user.getUserType(),
                        user.getName(), Boolean.FALSE, 0, 0,user.getUserName());

                //车辆总数
                Long totalNum = enterpriseDao.countQueryChildrenByCondition(user.getParentLink(), null);
                Long underNum = enterpriseDao.countDirectChildNum(user.getParentId());
                 // 直属下级数量
                treeUser.setUnderNum(Objects.nonNull(underNum) && underNum > 0? underNum.intValue():  0);
                // 包含下级数量
                treeUser.setTotalNum(Objects.nonNull(totalNum) && totalNum > 0? totalNum.intValue():  0);
                treeUser.setHasChild(Objects.nonNull(totalNum) && totalNum > 0);
                treeUsers.add(treeUser);
            }
        }
        return treeUsers;
    }


    @Override
    public Enterprise getEnterpriseByName (String entName) {
        return enterpriseDao.getEnterpriseByName(entName);
    }

    @Override
    public List<RemoteUserTreeDto> getChildStruct (TokenUser tokenUser, Long targetEntId) {
        /*权限判断*/
        if (targetEntId != null) {
            authService.checkEntAuth(tokenUser, targetEntId);
        }
        targetEntId = targetEntId == null ? tokenUser.getEntId() : targetEntId;
//        Enterprise root = enterpriseDao.getEnterpriseByEntId(targetEntId);
        return getEnterpriseTree(tokenUser, targetEntId, targetEntId == null, null, null)
                .stream()
                .map(this::convertToRemoteUserTreeDto)
                .collect(Collectors.toList());
    }

    private RemoteUserTreeDto convertToRemoteUserTreeDto (EnterpriseTreeResDto enterpriseTreeResDto) {
        return new RemoteUserTreeDto()
                .setUserId(enterpriseTreeResDto.getEntId())
                .setParentId(enterpriseTreeResDto.getParentId())
                .setUserType(enterpriseTreeResDto.getEntType())
                .setName(enterpriseTreeResDto.getEntName())
                .setHasChild(enterpriseTreeResDto.getHasChild())
                .setUnderNum(enterpriseTreeResDto.getDeviceCount())
                .setTotalNum(enterpriseTreeResDto.getAllDeviceCount());

    }
    @Override
    public IPage<RemoteUserResDto> getByParentIdPageApi(TokenUser tokenUser, Long parentId, Integer rowCount, Integer pageNO) {
        List<RemoteUserResDto> list = getByParentId(tokenUser, parentId);
        Page<RemoteUserResDto> page = Page.of(pageNO, rowCount, list.size());
        list.sort(Comparator.comparing(RemoteUserResDto::getUserId));
        List<List<RemoteUserResDto>> partition = Lists.partition(list, rowCount);
        int index = pageNO - 1;
        List<RemoteUserResDto> records = Collections.emptyList();
        if (index >= 0 && index < partition.size()) {
            records = partition.get(index);
            List<String> parentLinkList = records.stream().map(RemoteUserResDto::getParentLink).collect(Collectors.toList());
            CountDeviceByParentLinkListReqDto countDeviceByParentLinkListReqDto = new CountDeviceByParentLinkListReqDto(parentLinkList, Boolean.TRUE);

            List<CountDeviceByParentLinkListResDto> countDeviceByParentLinkListResDtoList = deviceService.countDeviceByParentLinkListApi(countDeviceByParentLinkListReqDto);
            Map<String, Integer> deviceSubCountMap = countDeviceByParentLinkListResDtoList.stream()
                    .collect(Collectors.toMap(CountDeviceByParentLinkListResDto::getParentLink, CountDeviceByParentLinkListResDto::getDeviceCount));
            countDeviceByParentLinkListReqDto.setSubFlag(Boolean.FALSE);
            countDeviceByParentLinkListResDtoList = deviceService.countDeviceByParentLinkListApi(countDeviceByParentLinkListReqDto);
            Map<String, Integer> deviceTotalCountMap = countDeviceByParentLinkListResDtoList.stream()
                    .collect(Collectors.toMap(CountDeviceByParentLinkListResDto::getParentLink, CountDeviceByParentLinkListResDto::getDeviceCount));
            records.forEach(user -> {
                user.setUnderCount(deviceSubCountMap.getOrDefault(user.getParentLink(), 0));
                user.setAllCount(deviceTotalCountMap.getOrDefault(user.getParentLink(), 0));
            });
        }
        page.setRecords(records);
        return page;
    }

    @Override
    public RemoteExportResDto getByParentIdForExport(Long parentId) {
        TokenUser user = UserContextHolder.getCurrentUser().get();
        if (Objects.nonNull(parentId)) {
            authService.checkEntAuth(user, parentId);
        } else {
            parentId = user.getEntId();
        }
        Enterprise parent = enterpriseDao.getById(parentId);
        List<BelongCustomersVo> belongCustomersVoList = enterpriseDao.getEnterpriseByParentId(parentId);
        List<Long> entIdList = belongCustomersVoList.stream()
                .map(BelongCustomersVo::getEntId)
                .collect(Collectors.toList());
        Map<Long, EnterpriseDeviceCountResDto> enterpriseDeviceCount = carService.getEnterpriseDeviceCount(entIdList);

        RemoteExportResDto remoteExportResDto = new RemoteExportResDto();
        String tablesHeader = excelHeaderBuilderService.exportEnterpriseByParentIdHeaders(user);
        remoteExportResDto.setTableHeads(tablesHeader);

        List<String[]> result = belongCustomersVoList.stream()
                .map(belongCustomersVo -> {
                    EnterpriseDeviceCountResDto enterpriseDeviceCountResDto = enterpriseDeviceCount.get(belongCustomersVo.getEntId());
                    return new String[]{parent.getEntName(), belongCustomersVo.getEntName(),
                            belongCustomersVo.getUserName(), belongCustomersVo.getLinkMan(),
                            belongCustomersVo.getPhone(), Objects.isNull(enterpriseDeviceCountResDto) ? "0" : enterpriseDeviceCountResDto.getDeviceCount().toString()};
                })
                .collect(Collectors.toList());
        remoteExportResDto.setResult(result);

        return remoteExportResDto;
    }

    @Override
    @Transactional
    public void updateForApi(TokenUser tokenUser, UpdateEnterpriseReqDto updateEnterpriseReqDto) {
        enterpriseService.update(tokenUser, EnterpriseConvertor.INSTANCE.fromUpdateEnterpriseReqDto(updateEnterpriseReqDto));
        employeeService.updateSubAlarm(updateEnterpriseReqDto.getEntId(), Objects.equals(updateEnterpriseReqDto.getSubAlarm(), 1));
    }
}
