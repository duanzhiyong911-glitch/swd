package com.swd.ljdw.function.pack.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.constant.ActivityConstant;
import com.swd.ljdw.function.pack.constant.CustomPackageTypeConstant;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageFunction;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.*;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.*;
import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarServiceVo;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientPackageFunctionRule;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProvider;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderDTO;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.enums.CustomPackageTypeEnum;
import com.swd.ljdw.function.pack.mapper.core.ClientPackageMapper;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.ClientCarServiceService;
import com.swd.ljdw.function.pack.service.feign.ClientUserService;
import com.swd.ljdw.function.pack.util.ChargeUtils;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.function.pack.util.RedisUtil;
import com.swd.ljdw.function.pack.util.VerifyUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * C端-自定义套餐表 服务实现类
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Slf4j
@Service
public class ClientPackageServiceImpl extends ServiceImpl<ClientPackageMapper, ClientPackage> implements ClientPackageService {

    @Autowired
    private ClientPackageFunctionRuleService clientPackageFunctionRuleServiceImpl;
    @Autowired
    private ClientPackageFunctionService clientPackageFunctionServiceImpl;
    @Autowired
    private ClientPackageAgentConfigService clientPackageAgentConfigServiceImpl;
    @Autowired
    private ClientOrderService clientOrderService;

    @Autowired
    private ServiceProviderService serviceProviderService;

    @Autowired
    private ClientUserService clientUserService;

    @Autowired
    private CarService carService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private ClientOrderServiceImpl orderServiceImpl;

    @Autowired
    @Lazy
    private ClientCarServiceService clientCarServiceService;
    @Autowired
    private ClientOrderPackageLogService clientOrderPackageLogService;

    @Transactional(rollbackFor = Exception.class,
            transactionManager = "coreTransactionManager")
    @Override
    public JsonResult create(ClientCustomPackageDTO packageEntityDTO) {

        // 更新套餐成本价字段
        ClientPackage customClientPackage = new ClientPackage();
        // 初始化销售价
        customClientPackage.setPrimePrice(BigDecimal.valueOf(0));

        packageEntityDTO.getFunctionRules().forEach(functionRule -> {
            // 计算成本价格
            customClientPackage.setPrimePrice(customClientPackage.getPrimePrice().add(functionRule.getPrimePrice()));
        });
        System.out.println("指导价：" + packageEntityDTO.getGuidingPrice() + "销售价:" + customClientPackage.getPrimePrice());
        // 指导价不可以小于成本价
        if (packageEntityDTO.getGuidingPrice().compareTo(customClientPackage.getPrimePrice()) < 0) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        // 保存套餐信息
        ClientPackage aClientPackage = new ClientPackage();
        BeanUtil.copyProperties(packageEntityDTO, aClientPackage);
        aClientPackage.setPackId(null);
        // 获取用户信息
        ServiceProviderDTO serviceProvider = serviceProviderService.getByServiceProviderId(packageEntityDTO.getServiceProviderId());
        baseMapper.insert(aClientPackage);

        // 创建默认套餐代理
        ClientPackageAgentConfig clientPackageAgentConfig = new ClientPackageAgentConfig();
        clientPackageAgentConfig.setEntType(serviceProvider.getType());
        clientPackageAgentConfig.setEntName(serviceProvider.getName());

        clientPackageAgentConfig.setEntId(packageEntityDTO.getServiceProviderId());
        clientPackageAgentConfig.setPackId(aClientPackage.getPackId());
        clientPackageAgentConfig.setOnSale(0);
        clientPackageAgentConfig.setAgentPrice(packageEntityDTO.getPrimePrice());
        clientPackageAgentConfig.setSalePrice(packageEntityDTO.getGuidingPrice());
        clientPackageAgentConfig.setDiscount(100);
        clientPackageAgentConfig.setEntParentId(-1L);
        // 保存代理配置
        clientPackageAgentConfigServiceImpl.save(clientPackageAgentConfig);

        //  判断是否配置增值功能
        if (!CollectionUtils.isEmpty(packageEntityDTO.getFunctionRules())) {
            packageEntityDTO.getFunctionRules().forEach(functionRule -> {
                // 保存功能规则
                ClientPackageFunctionRule clientPackageFunctionRule = new ClientPackageFunctionRule();
                BeanUtil.copyProperties(functionRule, clientPackageFunctionRule);
                clientPackageFunctionRule.setRuleId(null);
                clientPackageFunctionRule.setPackId(aClientPackage.getPackId());
                clientPackageFunctionRuleServiceImpl.save(clientPackageFunctionRule);

                // 保存功能套餐规则关联信息
                ClientPackageFunction functionPackage = new ClientPackageFunction();
                functionPackage.setPackId(aClientPackage.getPackId())
                        .setRuleId(clientPackageFunctionRule.getRuleId())
                        .setFuncId(functionRule.getFuncId());
                clientPackageFunctionServiceImpl.save(functionPackage);
            });
            customClientPackage.setPackId(aClientPackage.getPackId());
            baseMapper.updateById(customClientPackage);
        }
        return JsonResponseUtil.succ("操作成功");
    }

    @Override
    public JsonResult<List<ClientCustomPackageListVO>> select(PackageListConditionDTO packageListConditionDTO) {
        int oldPageIndex = packageListConditionDTO.getPageIndex();
        int pageIndex = (packageListConditionDTO.getPageIndex() - 1) * packageListConditionDTO.getPageSize();
        packageListConditionDTO.setPageIndex(pageIndex);
        List<ClientCustomPackageListVO> packageListVOS = baseMapper.selectCustomPackagesListByServiceProviderId(
                packageListConditionDTO.getServiceProviderId(),
                packageListConditionDTO);
        // 失效套餐集合
        List<ClientCustomPackageListVO> failPackagePackageListVO = new ArrayList<>();

        // 判断是否在有效期内条件
        Date nowDate = DateTimeUtil.getUTCDate();
        packageListVOS.forEach(item -> {
            // 失效
            if (item.getEndTime().compareTo(nowDate) < 0 || item.getStartTime().compareTo(nowDate) > 0) {
                item.setPackStatus(0);
                if (item.getOnSale().equals(1)) {
                    item.setOnSale(0);
                    failPackagePackageListVO.add(item);
                }
            }
            // 有效
            if (item.getStartTime().compareTo(nowDate) <= 0 && item.getEndTime().compareTo(nowDate) >= 0) {
                item.setPackStatus(1);
            }
        });
        // 数据总数
        Long totalCount = baseMapper.selectCustomPackagesCountByServiceProviderId(
                packageListConditionDTO.getServiceProviderId(),
                packageListConditionDTO);
        // 是否有需要修改上架的套餐
        if (failPackagePackageListVO.size() > 0) {
            // 异步修改失效套餐上下架状态
            ThreadUtil.execAsync(() -> {
                failPackagePackageListVO.forEach(item -> {
                    ClientPackageAgentConfig clientPackageAgentConfig = new ClientPackageAgentConfig();
                    clientPackageAgentConfig.setAgentConfigId(item.getAgentConfigId());
                    clientPackageAgentConfig.setOnSale(0);
                    clientPackageAgentConfigServiceImpl.updateById(clientPackageAgentConfig);
                    log.info("异步修改上架失效套餐：{} 状态为下架", item.getAgentConfigId());
                });
            });
        }
        // 总页数
        Long totalPage = totalCount % packageListConditionDTO.getPageSize() == 0 ?
                totalCount / packageListConditionDTO.getPageSize() :
                totalCount / packageListConditionDTO.getPageSize() + 1;
        return JsonResponseUtil.succ(packageListVOS,
                Integer.valueOf(String.valueOf(totalCount)),
                Integer.valueOf(String.valueOf(oldPageIndex)),
                Integer.valueOf(String.valueOf(totalPage)));

    }

    @Override
    public List<ClientPackage> selectCustomPackageByConditions(String packName, Long serviceProviderId, Integer onSale, Integer packType) {
        return baseMapper.selectCustomPackageByConditions(packName, serviceProviderId,onSale,packType);
    }

    @Transactional(rollbackFor = Exception.class,
            transactionManager = "coreTransactionManager")
    @Override
    public int deleteCustomPackageById(Long packId) {
        // 删除套餐
        int res = baseMapper.deleteById(packId);
        boolean functionPackageRemoveRes = false;
        boolean ruleRemoveRes = false;

        if (res > 0) {
            // 删除规则信息
            LambdaQueryWrapper<ClientPackageFunctionRule> packFuncRule = new LambdaQueryWrapper<>();
            packFuncRule.eq(ClientPackageFunctionRule::getPackId, packId);
            ruleRemoveRes = clientPackageFunctionRuleServiceImpl.remove(packFuncRule);

            // 删除套餐规则功能关联信息
            LambdaQueryWrapper<ClientPackageFunction> packFunc = new LambdaQueryWrapper<>();
            packFunc.eq(ClientPackageFunction::getPackId, packId);
            functionPackageRemoveRes = clientPackageFunctionServiceImpl.remove(packFunc);

            // 删除套餐代理配置
            LambdaUpdateWrapper<ClientPackageAgentConfig> agentConfigWrappers = Wrappers.lambdaUpdate(ClientPackageAgentConfig.class);
            agentConfigWrappers.eq(ClientPackageAgentConfig::getPackId,packId);
            clientPackageAgentConfigServiceImpl.remove(agentConfigWrappers);

        }
        return functionPackageRemoveRes && ruleRemoveRes ? 1 : 0;
    }


    @Override
    @Transactional(rollbackFor = Exception.class,
            transactionManager = "coreTransactionManager")
    public int updateCustomPackageCondition(ClientCustomPackageDTO customPackageDTO) {
        ClientPackage aClientPackage = new ClientPackage();
        BeanUtil.copyProperties(customPackageDTO, aClientPackage);
        // 更新套餐信息
        aClientPackage.setPrimePrice(BigDecimal.valueOf(0));
        // 获取原有功能规则信息
        LambdaQueryWrapper<ClientPackageFunctionRule> oldFunRulesWrapper = Wrappers.lambdaQuery(ClientPackageFunctionRule.class);
        oldFunRulesWrapper.eq(ClientPackageFunctionRule::getPackId, customPackageDTO.getPackId());

        List<ClientPackageFunctionRule> collect = customPackageDTO.getFunctionRules().stream()
                .filter(val -> Objects.nonNull(val.getPrimePrice()))
                .map(rule -> {
                    // 计算套餐成本
                    aClientPackage.setPrimePrice(aClientPackage.getPrimePrice().add(rule.getPrimePrice()));
                    return new ClientPackageFunctionRule()
                            .setPrimePrice(rule.getPrimePrice())
                            .setRuleId(rule.getRuleId());
                })
                .collect(Collectors.toList());
        boolean updateRes = false;
        if (!CollectionUtils.isEmpty(collect)) {
            // 更新功能规则信息
            updateRes = clientPackageFunctionRuleServiceImpl.updateBatchById(collect);
        }
        int res = baseMapper.updateById(aClientPackage);
        return updateRes && res > 0 ? 1 : 0;
    }

    @Override
    public PackageVO detail(Long packId) {
        PackageVO packageVOS = baseMapper.selectCustomPackageAndFunctionRuleByPackId(packId);
        return packageVOS;
    }

    @Override
    public int updateStatus(Long agentConfigId, Integer onSale) {
        ClientPackageAgentConfig clientPackageAgentConfig = new ClientPackageAgentConfig();
        clientPackageAgentConfig.setOnSale(onSale);
        LambdaUpdateWrapper<ClientPackageAgentConfig> updateWrapper = Wrappers.lambdaUpdate(ClientPackageAgentConfig.class);
        updateWrapper.eq(ClientPackageAgentConfig::getAgentConfigId, agentConfigId);
        boolean res = clientPackageAgentConfigServiceImpl.update(clientPackageAgentConfig, updateWrapper);
        return res ? 1 : 0;
    }

    @Override
    public JsonResult<List<CustomPackageListVO>> selectCustomPackageList(ClientCustomPackageListDTO
                                                                                 packageEntityDTO) {
        //分页参数Page
        Page<ClientPackage> page = new Page(packageEntityDTO.getPageIndex(), packageEntityDTO.getPageSize());
        // 判断是否在有效期内条件
        Date nowDate = DateTimeUtil.getUTCDate();
        // 组装套餐筛选条件
        LambdaQueryWrapper<ClientPackage> wrapper = getPackageLambdaQueryWrapper(packageEntityDTO, nowDate);

        Page<ClientPackage> clientCustomPackagePage = baseMapper.selectPage(page, wrapper);
        List<ClientPackage> records = clientCustomPackagePage.getRecords();

        List<CustomPackageListVO> collect = records.stream().map(item -> {
            CustomPackageListVO customPackageListVO = new CustomPackageListVO();
            BeanUtils.copyProperties(item, customPackageListVO);
            // 失效
            if (item.getEndTime().compareTo(nowDate) < 0 || item.getStartTime().compareTo(nowDate) > 0) {
                customPackageListVO.setPackStatus(0);
            }
            // 有效
            if (item.getStartTime().compareTo(nowDate) <= 0 && item.getEndTime().compareTo(nowDate) >= 0) {
                customPackageListVO.setPackStatus(1);
            }
            return customPackageListVO;
        }).collect(Collectors.toList());
        return JsonResponseUtil.succ(collect,
                Integer.valueOf(String.valueOf(clientCustomPackagePage.getTotal())),
                Integer.valueOf(String.valueOf(clientCustomPackagePage.getCurrent())),
                Integer.valueOf(String.valueOf(clientCustomPackagePage.getPages())));
    }

    @NotNull
    private static LambdaQueryWrapper<ClientPackage> getPackageLambdaQueryWrapper(
            ClientCustomPackageListDTO packageEntityDTO, Date nowDate) {

        LambdaQueryWrapper<ClientPackage> wrapper = new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(packageEntityDTO.getPackId())) {
            wrapper.eq(ClientPackage::getPackId, packageEntityDTO.getPackId());
        }
        if (StrUtil.isNotEmpty(packageEntityDTO.getPackName())) {
            wrapper.like(ClientPackage::getPackName, packageEntityDTO.getPackName());
        }
        if (Objects.nonNull(packageEntityDTO.getPackType())) {
            wrapper.eq(ClientPackage::getPackType, packageEntityDTO.getPackType());
        }
        if (Objects.nonNull(packageEntityDTO.getWirelessType()) && !packageEntityDTO.getWirelessType().equals(2)) {
            wrapper.eq(ClientPackage::getWirelessType, packageEntityDTO.getWirelessType());
        }
        if (Objects.nonNull(packageEntityDTO.getStandard())) {
            wrapper.eq(ClientPackage::getStandard, packageEntityDTO.getStandard());
        }
        if (Objects.nonNull(packageEntityDTO.getUniversal())) {
            wrapper.eq(ClientPackage::getUniversal, packageEntityDTO.getUniversal());
        }

        if (Objects.nonNull(packageEntityDTO.getPackStatus())) {
            // 无效
            if (packageEntityDTO.getPackStatus().equals(0)) {
                // 当前时间>结束时间
                wrapper.lt(ClientPackage::getEndTime, nowDate);
                // 当前时间<开始时间
                wrapper.or().gt(ClientPackage::getStartTime, nowDate);
            }
            // 生效
            if (packageEntityDTO.getPackStatus().equals(1)) {
                // 当前时间>=开始时间
                wrapper.le(ClientPackage::getStartTime, nowDate);
                // 当前时间<=结束时间
                wrapper.ge(ClientPackage::getEndTime, nowDate);
            }
        }
        return wrapper;
    }

    @Override
    public void exportPackage(ClientCustomPackageExportDTO customPackageExportDTO, HttpServletResponse response) {
        // todo 后期拓展支持国际化
        // Long serviceProviderId = customPackageExportDTO.getServiceProviderId();
        // ServiceProviderDTO serviceProvider = remoteServiceProviderService.getByServiceProviderId(serviceProviderId);

        String lang = "CN";
        List<String[]> result = new ArrayList<>();//导出标题
        String[] titiles = null;
        if (lang.contains("CN")) {
            titiles = new String[]{"编号", "套餐名称", "套餐类型", "适用类型", "通用套餐", "标配套餐", "成本价（元）", "指导价（元）",
                    "套餐状态", "开始时间", "结束时间"};
            result.add(titiles);
        } else if (lang.contains("HK") || lang.contains("TW")) {
            titiles = new String[]{"編號", "套餐名稱", "套餐類型", "適用類型", "通用套餐", "標配套餐", "成本價（元）", "指導價（元）",
                    "套餐狀態", "開始時間", "結束時間"};
            result.add(titiles);
        } else {
            titiles = new String[]{"Number", "Package Name", "Package Type", "Applicable Type", "General Package",
                    "Standard Package", "Cost Price (Yuan)", "Guide Price (Yuan)", "Package Status", "start time ", "end time"};
            result.add(titiles);
        }
        ClientCustomPackageListDTO clientCustomPackageListDTO = new ClientCustomPackageListDTO();
        BeanUtils.copyProperties(customPackageExportDTO, clientCustomPackageListDTO);
        // 判断是否在有效期内条件
        Date nowDate = DateTimeUtil.getUTCDate();
        // 组装套餐筛选条件
        LambdaQueryWrapper<ClientPackage> wrapper = getPackageLambdaQueryWrapper(clientCustomPackageListDTO, nowDate);
        List<ClientPackage> aClientPackages = baseMapper.selectList(wrapper);

        aClientPackages.stream().map(item -> {
            CustomPackageListVO customPackageListVO = new CustomPackageListVO();
            BeanUtils.copyProperties(item, customPackageListVO);
            // 失效
            if (item.getEndTime().compareTo(nowDate) < 0 || item.getStartTime().compareTo(nowDate) > 0) {
                customPackageListVO.setPackStatus(0);
            }
            // 有效
            if (item.getStartTime().compareTo(nowDate) <= 0 && item.getEndTime().compareTo(nowDate) >= 0) {
                customPackageListVO.setPackStatus(1);
            }
            return customPackageListVO;
        }).forEach(customPackage -> {
            System.out.println(JSON.toJSONString(customPackage));
            String[] allPropertyValues = new String[]{
                    customPackage.getPackId().toString(),
                    customPackage.getPackName(),
                    CustomPackageTypeEnum.map.get(customPackage.getPackType()),
                    "0".equals(customPackage.getWirelessType()) ? "有线" : "无线",
                    "0".equals(customPackage.getUniversal()) ? "否" : "是",
                    "0".equals(customPackage.getStandard()) ? "否" : "是",
                    customPackage.getPrimePrice(),
                    customPackage.getGuidingPrice(),
                    customPackage.getPackStatus() == 0 ? "失效" : "生效",
                    DateTimeUtil.dateTimeToString(customPackage.getStartTime()),
                    DateTimeUtil.dateTimeToString(customPackage.getEndTime())
            };
            result.add(allPropertyValues);
        });
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @Override
    public void exportPackageList(PackageListConditionDTO packageListConditionDTO, HttpServletResponse response) {
        // todo 后期拓展支持国际化
        // Long serviceProviderId = packageListConditionDTO.getServiceProviderId();
        // ServiceProviderDTO serviceProvider = remoteServiceProviderService.getByServiceProviderId(serviceProviderId);

        String lang = "CN";
        List<String[]> result = new ArrayList<String[]>();//导出标题
        String[] titiles = null;
        if (lang.contains("CN")) {
            titiles = new String[]{"编号", "套餐名称", "套餐类型", "套餐状态", "代理价（元）", "销售价（元）", "销售折扣（%）", "状态"};
            result.add(titiles);
        } else if (lang.contains("HK") || lang.contains("TW")) {
            titiles = new String[]{"編號", "套餐名稱", "套餐類型", "套餐狀態", "代理價（元）", "銷售價（元）", "銷售折扣（%）", "狀態"};
            result.add(titiles);
        } else {
            titiles = new String[]{"Number", "Package Name", "Package Type", "Package Status", "Agent Price (Yuan)",
                    "Sales Price (Yuan)", "Sales Discount (%)", "Status"};
            result.add(titiles);
        }
        packageListConditionDTO.setPageIndex(null);
        packageListConditionDTO.setPageSize(null);
        // 导出套餐列表
        List<ClientCustomPackageListVO> packageListVOS = baseMapper.selectCustomPackagesListByServiceProviderId(
                packageListConditionDTO.getServiceProviderId(),
                packageListConditionDTO);
        // 判断是否在有效期内条件
        Date nowDate = DateTimeUtil.getUTCDate();
        packageListVOS.forEach(item -> {
            // 失效
            if (item.getEndTime().compareTo(nowDate) < 0 || item.getStartTime().compareTo(nowDate) > 0) {
                item.setPackStatus(0);
            }
            // 有效
            if (item.getStartTime().compareTo(nowDate) <= 0 && item.getEndTime().compareTo(nowDate) >= 0) {
                item.setPackStatus(1);
            }
            String[] allPropertyValues = new String[]{
                    String.valueOf(item.getAgentConfigId()),
                    item.getPackName(),
                    CustomPackageTypeEnum.map.get(item.getPackType()),
                    item.getPackStatus() == 0 ? "失效" : "生效",
                    String.valueOf(item.getAgentPrice()),
                    String.valueOf(item.getGuidingPrice()),
                    String.valueOf(item.getDiscount()),
                    item.getOnSale() == 0 ? "下架" : "上架"};
            result.add(allPropertyValues);
        });
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @Override
    public List<ClientPackageListVo> getPackageList(ToClientUser toClientUser, ClientPackageListDto clientPackageListDto, ToClientUser clientUser) {
        String lang = toClientUser.getLang();
        if (Objects.equals(clientPackageListDto.getPackType(),CustomPackageTypeEnum.PHONE_POSITION.getCode())||
                Objects.equals(clientPackageListDto.getPackType(),CustomPackageTypeEnum.ADD_FRIENDS_COUNT.getCode())) {
            Long serviceUserId=clientPackageListDto.getServiceProviderId();
            if (Objects.isNull(serviceUserId)){
                ToClientUser userInfo = clientUserService.getByUserId(toClientUser.getUserId());
                serviceUserId = userInfo.getEntId();
            }
            clientPackageListDto.setServiceProviderId(serviceUserId);
        } else {
            Assert.notNull(clientPackageListDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
            if (Objects.isNull(clientPackageListDto.getServiceProviderId())) {
                CarDto car = carService.getByCarId(clientPackageListDto.getCarId());
                if (Objects.isNull(car)) {
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                ServiceProviderDTO serviceProviderDTO = serviceProviderService.getServiceProviderByImei(car.getImei());
                //设备对应B端用户id作为服务商id
                clientPackageListDto.setServiceProviderId(serviceProviderDTO.getId());
            }
        }

        List<ClientPackageListVo> packageListVos = baseMapper.getPackageListByServiceProviderId(clientPackageListDto);
        if((packageListVos == null || packageListVos.size() == 0) && Objects.equals(UserConstant.USER_TYPE_CAR, clientUser.getUserType())){
            clientPackageListDto.setServiceProviderId(UserConstant.SUPER_ADMIN_NUM);
            packageListVos = baseMapper.getPackageListByServiceProviderId(clientPackageListDto);
        }
        boolean isDiscountActiveUser = checkDiscountActiveUser(toClientUser);
        // 判断是否在有效期内条件
        Date nowDate = DateTimeUtil.getUTCDate();
        packageListVos.forEach(packageListVo -> {
            List<PackageFunctionRuleVO> functionRuleVos = getFunctionRuleByPackId(packageListVo.getPackId());
            packageListVo.setPackageFunctionRuleVOList(functionRuleVos);

            if (packageListVo.getPackType().equals(CustomPackageTypeConstant.PHONE_POSITION)){
                if(isDiscountActiveUser){
                    packageListVo.setDiscount(75);
                }
            }
            // 计算真实销售价
            BigDecimal actualPrice = VerifyUtil.calcActualPrice(packageListVo.getSalePrice(), packageListVo.getDiscount());
            packageListVo.setActualPrice(new BigDecimal(actualPrice.stripTrailingZeros().toPlainString()));
            // 失效
            if (packageListVo.getEndTime().compareTo(nowDate) > 0 || packageListVo.getStartTime().compareTo(nowDate) > 0) {
                packageListVo.setPackStatus(0);
            }
            // 生效
            if (packageListVo.getStartTime().compareTo(nowDate) <= 0 && packageListVo.getEndTime().compareTo(nowDate) >= 0) {
                packageListVo.setPackStatus(1);
            }
        });
        return packageListVos;
    }

    @Override
    public List<ClientPackageListVo> getAbroadPackageList(ToClientUser toClientUser, ClientPackageListDto clientPackageListDto) {
        String lang = toClientUser.getLang();
        if (Objects.equals(clientPackageListDto.getPackType(),CustomPackageTypeEnum.PHONE_POSITION.getCode())||
                Objects.equals(clientPackageListDto.getPackType(),CustomPackageTypeEnum.ADD_FRIENDS_COUNT.getCode())) {
            Long serviceUserId=clientPackageListDto.getServiceProviderId();
            if (Objects.isNull(serviceUserId)){
                ToClientUser userInfo = clientUserService.getByUserId(toClientUser.getUserId());
                serviceUserId = userInfo.getEntId();
            }
            clientPackageListDto.setServiceProviderId(serviceUserId);
        } else {
            Assert.notNull(clientPackageListDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
            if (Objects.isNull(clientPackageListDto.getServiceProviderId())) {
                CarDto car = carService.getByCarId(clientPackageListDto.getCarId());
                if (Objects.isNull(car)) {
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                ServiceProviderDTO serviceProviderDTO = serviceProviderService.getServiceProviderByImei(car.getImei());
                //设备对应B端用户id作为服务商id
                clientPackageListDto.setServiceProviderId(serviceProviderDTO.getId());
            }
        }

        List<ClientPackageListVo> packageListVos = baseMapper.getPackageListByServiceProviderId(clientPackageListDto);
        if((packageListVos == null || packageListVos.size() == 0) && Objects.equals(UserConstant.USER_TYPE_CAR,toClientUser.getUserType())){
            clientPackageListDto.setServiceProviderId(UserConstant.SUPER_ADMIN_NUM);
            packageListVos = baseMapper.getPackageListByServiceProviderId(clientPackageListDto);
        }
        // 判断是否在有效期内条件
        Date nowDate = DateTimeUtil.getUTCDate();
        packageListVos.forEach(packageListVo -> {
            List<PackageFunctionRuleVO> functionRuleVos = getFunctionRuleByPackId(packageListVo.getPackId());
            packageListVo.setPackageFunctionRuleVOList(functionRuleVos);
            // 计算真实销售价
            BigDecimal actualPrice = VerifyUtil.calcActualPrice(packageListVo.getSalePrice(), packageListVo.getDiscount());
            packageListVo.setActualPrice(new BigDecimal(actualPrice.stripTrailingZeros().toPlainString()));
            // 失效
            if (packageListVo.getEndTime().compareTo(nowDate) > 0 || packageListVo.getStartTime().compareTo(nowDate) > 0) {
                packageListVo.setPackStatus(0);
            }
            // 生效
            if (packageListVo.getStartTime().compareTo(nowDate) <= 0 && packageListVo.getEndTime().compareTo(nowDate) >= 0) {
                packageListVo.setPackStatus(1);
            }

        });
        return packageListVos;
    }

    /**
     * 是否是折扣活动用户
     * @param toClientUser
     * @return
     */
    private boolean checkDiscountActiveUser(ToClientUser toClientUser) {
        String clientActivityKey = RedisUtil.getClientActivityKey(toClientUser.getUserId());

        // 判断缓存是否过期
        Map<String, String> allParams = redisService.getAll(clientActivityKey);
        if(CollectionUtils.isEmpty(allParams)){
           return false;
        }

        String warmUpUserType = redisService.get(clientActivityKey, RedisConstant.WARM_UP_USER_TYPE);
        if(ActivityConstant.WARM_UP_NOT_TARGET.equals(warmUpUserType)
                || ActivityConstant.WARM_UP_OLD_USER.equals(Integer.valueOf(warmUpUserType))){
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date warmUpExpireTime;
        Date warmUpNoDisplayLabelTime;
        try {
            warmUpNoDisplayLabelTime = sdf.parse(redisService.get(clientActivityKey, RedisConstant.WARM_UP_NO_DISPLAY_LABEL_TIME));
            warmUpExpireTime = sdf.parse(redisService.get(clientActivityKey, RedisConstant.WARM_UP_EXPIRE_TIME));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        Date currentTime = DateTimeUtil.getUTCDate();
        LambdaUpdateWrapper<ClientOrder> queryWrapper = Wrappers.lambdaUpdate(ClientOrder.class);
        queryWrapper.gt(ClientOrder::getCreateTime,warmUpExpireTime)
                .lt(ClientOrder::getCreateTime,warmUpNoDisplayLabelTime)
                .eq(ClientOrder::getStatus,1)
                .eq(ClientOrder::getPayUserId,toClientUser.getUserId());
        List<ClientOrder> list = orderServiceImpl.list(queryWrapper);
        if(list.size() > 0){
            log.info("已购买过折扣套餐！");
            return false;
        }
        boolean in = DateUtil.isIn(currentTime, warmUpExpireTime, warmUpNoDisplayLabelTime);
        return in;
    }

    @Override
    public List<PackageFunctionRuleVO> getFunctionRuleByPackId(Long packId) {
        return baseMapper.getFunctionRuleByPackId(packId);
    }

    @Override
    public JsonResult<List<ClientCustomPackageListVO>> getAllPackageListV2(ToClientUser clientUser, ClientPackageListDto clientPackageListDto) {
        PackageListConditionDTO condition = new PackageListConditionDTO();
        condition.setPackType(clientPackageListDto.getPackType());
        condition.setOnSale(1);
        Long serviceUserId=clientPackageListDto.getServiceProviderId();

        if (Objects.isNull(serviceUserId)){
            ToClientUser userInfo = clientUserService.getByUserId(clientUser.getUserId());
            serviceUserId = userInfo.getEntId();
        }

        List<ClientCustomPackageListVO> packageListVOS = baseMapper.selectCustomPackagesListByServiceProviderId(serviceUserId,condition);

        // 判断是否在有效期内条件
        Date nowDate = DateTimeUtil.getUTCDate();
        packageListVOS.forEach(item -> {
            // 失效
            if (item.getEndTime().compareTo(nowDate) < 0 || item.getStartTime().compareTo(nowDate) > 0) {
                item.setPackStatus(0);
            }
            // 有效
            if (item.getStartTime().compareTo(nowDate) <= 0 && item.getEndTime().compareTo(nowDate) >= 0) {
                item.setPackStatus(1);
            }
        });

        return JsonResponseUtil.succ(packageListVOS);
    }

    @Override
    public ClientPurchasedVo getPurchasedInfo(Long carId) {
        if(ObjectUtils.isEmpty(carId)){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        CarDto byCarId = carService.getByCarId(carId);
        if (ObjectUtils.isEmpty(byCarId)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        ToClientCarServiceVo carService = clientCarServiceService.getByCarId(carId);

        ClientOrder clientOrder = clientOrderService.selectOneByCarId(carId);
        ClientPurchasedVo clientPurchasedVo = new ClientPurchasedVo();
        clientPurchasedVo.setCarId(carId);
        clientPurchasedVo.setImei(byCarId.getImei());
        clientPurchasedVo.setMachineName(byCarId.getMachineName());
        if (!ObjectUtils.isEmpty(carService.getExpTime())){
            clientPurchasedVo.setExpTime(carService.getExpTime());
            // 服务是否过期
            int i = carService.getExpTime().compareTo(DateTimeUtil.getUTCNowTime()) > 0 ? 0 : 1;
            clientPurchasedVo.setExpired(i);
        }

        if (ObjectUtils.isEmpty(clientOrder)){
            clientPurchasedVo.setIsBuy(YseOrNoConstant.NO);
            return clientPurchasedVo;
        }else {
            if (clientOrder.getPayUserId() != null && clientOrder.getPayUserId() == -1){
                //虚拟订单
                clientPurchasedVo.setIsBuy(YseOrNoConstant.NO);
            }else {
                clientPurchasedVo.setIsBuy(YseOrNoConstant.YES);
            }
        }

        ClientOrderPackageLog clientOrderPackageLog = clientOrderPackageLogService.getById(clientOrder.getOrderPackLogId());
        if (ObjectUtils.isEmpty(clientOrderPackageLog)){
            return clientPurchasedVo;
        }

        BeanUtil.copyProperties(clientOrderPackageLog, clientPurchasedVo);
        BigDecimal salePrice = clientPurchasedVo.getSalePrice();
        Integer discount = clientPurchasedVo.getDiscount();
        if (Objects.nonNull(salePrice) && Objects.nonNull(discount)) {
            // 计算真实销售价
            BigDecimal actualPrice = VerifyUtil.calcActualPrice(salePrice, discount);
            clientPurchasedVo.setActualPrice(new BigDecimal(actualPrice.stripTrailingZeros().toPlainString()));
        }
        return clientPurchasedVo;
    }

    @Override
    public ClientPackagePaymentDetailVo getPackagePaymentDetail(ClientPackagePaymentDetailDTO c) {
        if(ObjectUtils.isEmpty(c.getCarId())){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        CarDto byCarId = carService.getByCarId(c.getCarId());
        if (ObjectUtils.isEmpty(c.getServiceProviderId())){
            ServiceProvider serviceProviderInfoByCarId = serviceProviderService.getServiceProviderInfoByCarId(c.getCarId());
            c.setServiceProviderId(serviceProviderInfoByCarId.getId());
        }
        ToClientCarServiceVo carService = clientCarServiceService.getByCarId(c.getCarId());
        if (ObjectUtils.isEmpty(c.getPackId())){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        ClientPackageAgentListVO clientAgentConfig = clientPackageAgentConfigServiceImpl.getClientAgentConfig(c.getPackId(), c.getServiceProviderId());

        if (ObjectUtils.isEmpty(clientAgentConfig)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        ClientPackagePaymentDetailVo packagePaymentDetailVo = new ClientPackagePaymentDetailVo();
        //实际应付金额
        BigDecimal realAmount = VerifyUtil.calcActualPrice(clientAgentConfig.getSalePrice(), clientAgentConfig.getDiscount());
        BigDecimal actPayAmount = ChargeUtils.getActPayAmount(realAmount);
        packagePaymentDetailVo.setActualPrice(actPayAmount.toString());
        //手续费
        BigDecimal charge = ChargeUtils.getCharge(actPayAmount, VerifyUtil.calcActualPrice(clientAgentConfig.getSalePrice(), clientAgentConfig.getDiscount()));
        packagePaymentDetailVo.setCommission(charge.toString());
        packagePaymentDetailVo.setPackName(clientAgentConfig.getPackName());
        packagePaymentDetailVo.setImei(byCarId.getImei());
        packagePaymentDetailVo.setExpTime(carService.getExpTime());
        packagePaymentDetailVo.setSalePrice(clientAgentConfig.getSalePrice().toString());

        return packagePaymentDetailVo;
    }

    @Override
    public ClientPackageChargeVo calculateFees(ClientPackageChargeDTO clientPackageChargeDTO) {
        if (clientPackageChargeDTO.getPayType().equals(PayTypeConstant.STRIPE)){
            BigDecimal amount = new BigDecimal(clientPackageChargeDTO.getAmount()).setScale(2,BigDecimal.ROUND_DOWN);
            BigDecimal actPayAmount = ChargeUtils.getActPayAmount(amount);
            BigDecimal charge = ChargeUtils.getCharge(actPayAmount, amount);
            ClientPackageChargeVo clientPackageChargeVo = ClientPackageChargeVo.builder()
                    .actualPayPrice(actPayAmount.toString())
                    .commission(charge.toString())
                    .build();
            return clientPackageChargeVo;
        }
        throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
    }

    @Override
    public VaildPackageVo validPackage(String imei) {
        CarDto byImei = carService.getByImei(imei);
        if (Objects.isNull(byImei)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long carId = byImei.getCarId();
        ClientOrder clientOrder = clientOrderService.selectOneByCarId(carId);

        if (Objects.isNull(clientOrder)) {
            return new VaildPackageVo(YseOrNoConstant.NO);
        }

        ClientOrderPackageLog clientOrderPackageLog = clientOrderPackageLogService.getById(clientOrder.getOrderPackLogId());

        if (Objects.isNull(clientOrderPackageLog)) {
            return new VaildPackageVo(YseOrNoConstant.NO);
        }
        ToClientCarServiceVo carService = clientCarServiceService.getByCarId(carId);

        if (carService == null || carService.getExpTime() == null){
            return new VaildPackageVo(YseOrNoConstant.NO);
        }

        // 服务是否过期
        int i = carService.getExpTime().compareTo(DateTimeUtil.getUTCNowTime()) > 0 ? 0 : 1;

        if (i == 1) {
            return new VaildPackageVo(YseOrNoConstant.NO);
        }

        return new VaildPackageVo(YseOrNoConstant.YES);
    }
}
