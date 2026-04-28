package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.enums.AccountInOutTypeEnum;
import com.swd.ljdw.user.enums.AccountTypeEnum;
import com.swd.ljdw.user.enums.TradeTypeEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.ProfitSharingConfigVersionMapper;
import com.swd.ljdw.user.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分账业务逻辑处理
 *
 * @author LiuYadai 2023年1月29日11:19:31
 */
@Slf4j
@Service
public class ProfitSharingBizHandler {

//    @Autowired
//    private ToClientCarService clientCarService;

    @Autowired
    private IProfitSharingConfigService profitSharingConfigService;

    @Autowired
    private IAccountInfoService accountInfoService;

    @Autowired
    private IAccountInoutDetailService accountInoutDetailService;

    @Autowired
    private IProfitSharingDetailService profitSharingDetailService;

//    @Autowired
//    private ToClientOrderService toClientOrderService;

//    @Autowired
//    private IServiceProviderService serviceProviderService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private ProfitSharingConfigVersionMapper versionMapper;

    @Autowired
    private EnterpriseService enterpriseService;


//    /**
//     * 分账逻辑实现
//     *
//     * @deprecated C端1.3版本后弃用
//     */
//    @Deprecated
//    @Transactional(rollbackFor = Exception.class)
//    public void profit(RechargeOrderProfitSharingDTO profitDTO) {
//        // 入参校验
//        Assert.notNull(profitDTO, DetailedErrorType.PARAM_IS_NULL);
//        BigDecimal amount = profitDTO.getAmount();
//        Long orderId = profitDTO.getOrderId();
//        String currency = StringUtil.isBlank(profitDTO.getCurrency()) ? CurrencyEnum.CNY.getCurrency() : profitDTO.getCurrency();
//        if (Objects.isNull(amount) || amount.compareTo(BigDecimal.ZERO) < 0 || Objects.isNull(orderId)) {
//            log.error("充值订单{}分账失败，传入的参数非法！", orderId);
//            throw new BaseException(UserErrorType.PARAMETER_ERROR);
//        }
//        // 生成UUID作为redis锁的值value，"order.profit.lock."+订单号作为redis锁的key
//        String uuid = StringUtil.getUUID();
//        String orderIdStr = String.valueOf(orderId);
//        if(!tryLock(orderIdStr, uuid)){
//            //没获取到锁
//            log.info("充值订单 {} 没获取到锁，不允许分账,  ", orderId);
//            //释放已经获取的锁
//            releaseLock(orderIdStr, uuid);
//            return;
//        }
//        Long carId = profitDTO.getCarId();
//        // 根据订单信息分账
//        try {
//            this.profit(amount, orderId, currency, carId);
//        } finally {
//            // 释放锁
//            releaseLock(orderIdStr, uuid);
//        }
//    }

//    /**
//     * 分账实现
//     *
//     * @param amount
//     * @param orderId
//     * @param currency
//     * @param carId
//     * @deprecated C端1.3版本后弃用
//     */
//    @Deprecated
//    private void profit(BigDecimal amount, Long orderId, String currency, Long carId) {
//        // 判断充值订单是否符合分账条件一：C端设备充值订单
//        ToClientCar carInfo = clientCarService.getCarInfo(carId);
//        if (Objects.isNull(carInfo)) {
//            log.info("设备{}的充值订单{}不属于C端设备充值订单，不进行分账操作！", carId, orderId);
//            return;
//        }
//        // 判断充值订单是否已经支付成功
//        ClientOrder order = toClientOrderService.selectById(orderId);
//        if (Objects.isNull(order) || !PayStatusConstant.PAY_YES.equals(order.getStatus())) {
//            log.info("充值订单{}未完成支付，不进行分账操作！", orderId);
//            return;
//        }
//        // 判断订单是否已经进行过分账
//        if (profitSharingDetailService.checkOrderProfit(orderId)) {
//            log.info("充值订单{}已完成分账，不重复进行分账操作！", orderId);
//            return;
//        }
//        // 获取设备imei号
//        String imei = carInfo.getImei();
//        // 根据设备号imei获取该笔订单中需要参与分账的C端服务商分账配置信息
//        List<ProfitSharingConfigDTO> serviceProviderConfigList = profitSharingConfigService.getConfigByImei(imei);
//        if (CollUtil.isEmpty(serviceProviderConfigList)) {
//            log.error("设备{}的充值订单{}分账失败！获取C端服务商分账配置信息异常！", imei, orderId);
//            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//        }
//        // 计算出普通服务商的分账配置信息
//        Map<Long, ProfitSharingConfigDTO> serviceProviderConfigMap = this.calcServiceProviderProfitProportion(serviceProviderConfigList);
//        // 仅平台获利
//        if (serviceProviderConfigMap.isEmpty()) {
//            // 获取平台的分账账户：现取可用账户
//            AccountInfoDTO accountInfoDTO = accountInfoService.selectProfitAccount(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID, currency, AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
//            // 给平台账户加钱
//            int alter = accountInfoService.addBalance(accountInfoDTO, amount);
//            if (alter <= 0) {
//                log.error("服务商{}在充值订单{}中的分账获利失败！", ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID, orderId);
//                throw new BaseException(SourceErrorType.SERVICE);
//            }
//            // 给服务商swd累加金额
//            int alertServiceProviderBalance = serviceProviderService.updateServiceProviderAccruingAmount(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID, amount, currency);
//            if (alertServiceProviderBalance <= 0) {
//                log.error("充值订单" + orderId + "分账失败！", new BaseException(SourceErrorType.SERVICE));
//                throw new BaseException(SourceErrorType.SERVICE);
//            }
//            ProfitSharingConfigDTO profitSharingConfigDTO = profitSharingConfigService.buildDefaultConfig();
//            // 生成服务商的分账详单
//            ProfitSharingDetail detail = profitSharingDetailService.generateAndSaveOne(profitSharingConfigDTO, orderId,
//                    String.valueOf(orderId),imei, amount, currency,profitSharingConfigDTO.getServiceProviderId(),profitSharingConfigDTO.getServiceProviderName());
//            // 生成账户的收支明细
//            accountInoutDetailService.generateAndSaveOne(accountInfoDTO.getId(), detail.getId(), AccountInOutTypeEnum.IN, TradeTypeEnum.PROFIT_SHARING, amount);
//            return;
//        }
//        // 获取分账金额
//        List<ServiceProviderProfitDO> serviceProviderProfitDOs = this.calcProfitByProportion(serviceProviderConfigMap, amount, currency);
//        // 将分账金额累加至服务商与平台账户中
//        int alert = accountInfoService.addBalanceBatch(serviceProviderProfitDOs);
//        if (alert <= 0) {
//            log.error("充值订单" + orderId + "分账失败！", new BaseException(SourceErrorType.SERVICE));
//            throw new BaseException(SourceErrorType.SERVICE);
//        }
//        // 将分账金额累加至服务商维度的累积金额中
//        int alertServiceProviderBalance = serviceProviderService.addServiceProviderTotalBalance(serviceProviderProfitDOs, currency);
//        if (alertServiceProviderBalance <= 0) {
//            log.error("充值订单" + orderId + "分账失败！", new BaseException(SourceErrorType.SERVICE));
//            throw new BaseException(SourceErrorType.SERVICE);
//        }
//        // 生成分账详情
//        List<ProfitSharingDetail> detailList = profitSharingDetailService.generateAndSaveBatch(serviceProviderProfitDOs, orderId,order.getBusTradeNo(), imei, amount,order.getPayParentId(),order.getPayParentName());
//        // 生成账户的收支明细
//        accountInoutDetailService.generateAndSaveBatch(serviceProviderProfitDOs, detailList, AccountInOutTypeEnum.IN, TradeTypeEnum.PROFIT_SHARING);
//    }

    /**
     * 按服务商配置版本分账
     * 计算方式如下：
     * 假设平台比例10%，1级代理90%，2级代理75%，3级代理70%
     * 套餐成本为5元，1级代理价15元，2级代理价30元，3级级代理价45元
     * 3级代理商定售价为100元，归属3级代理的设备购买套餐
     * 平台收益=【（15-5）+5】+【（100-45）x10%】=20.5元
     * 1级代理收益=【30 - 15】+【（100-45）x （90%-75%）】=23.25元
     * 2级代理收益=【45 - 30】+【（100-45）x （75%-70%）】=17.75元
     * 3级代理收益=【45 - 45】+【（100-45）x 70%】=38.5元
     *
     * @param orderProfitDTO 订单分账实体
     */
    public void profitByConfigVersion(OrderProfitDTO orderProfitDTO) {
        String imei = orderProfitDTO.getImei();
        String currency = orderProfitDTO.getCurrency();
        //分账详单存储的是业务编号
        Long orderId = orderProfitDTO.getOrderId();
        String busTradeNo = orderProfitDTO.getBusTradeNo();
        // 判断订单是否已经进行过分账
        if (profitSharingDetailService.checkOrderProfit(orderId)) {
            log.info("充值订单{}已完成分账，不重复进行分账操作！", orderId);
            return;
        }
        BigDecimal amount = orderProfitDTO.getAmount();
        //1. 支付的时间（UTC时间）
        Date time = orderProfitDTO.getTime();
        //2. 获取各级的服务商的代理价格
        ClientAgentConfigDTO levelOne = orderProfitDTO.getLevelOne();
        ClientAgentConfigDTO levelTwo = orderProfitDTO.getLevelTwo();
        ClientAgentConfigDTO levelThree = orderProfitDTO.getLevelThree();
        //每级服务商的固定成本收益
        Map<Long, BigDecimal> fixedCostProfitMap = new HashMap<>();
        //3. 获取到支付时刻的各级服务商的分账配置信息
        Long entId;
        BigDecimal agentPrice;
        if (levelThree != null) {
            entId = levelThree.getEntId();
            agentPrice = levelThree.getAgentPrice();
            fixedCostProfitMap.put(levelThree.getEntId(), BigDecimal.ZERO);
            fixedCostProfitMap.put(levelTwo.getEntId(), levelThree.getAgentPrice().subtract(levelTwo.getAgentPrice()));
            fixedCostProfitMap.put(levelOne.getEntId(), levelTwo.getAgentPrice().subtract(levelOne.getAgentPrice()));
        } else if (levelTwo != null) {
            entId = levelTwo.getEntId();
            agentPrice = levelTwo.getAgentPrice();
            fixedCostProfitMap.put(levelTwo.getEntId(), BigDecimal.ZERO);
            fixedCostProfitMap.put(levelOne.getEntId(), levelTwo.getAgentPrice().subtract(levelOne.getAgentPrice()));
        } else if (levelOne != null) {
            entId = levelOne.getEntId();
            agentPrice = levelOne.getAgentPrice();
            fixedCostProfitMap.put(levelOne.getEntId(), BigDecimal.ZERO);
        } else {
            agentPrice = BigDecimal.ZERO;
            entId = ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID;
        }
        //判定仅仅平台获益
        boolean onlyPlatform = false;
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);

        //如果企业（服务商）是停用的，收益属于平台
        if(enterprise == null || ProfitSharingConstant.ACCOUNT_STATUS_DISABLE==enterprise.getStatus()){
            onlyPlatform = true;
        }
        //4. 分账计算
        // 4.1 仅平台获利
        if (onlyPlatform || ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID.equals(entId)) {
            // 获取平台的分账账户：现取可用账户
            AccountInfoDTO accountInfoDTO = accountInfoService.selectProfitAccount(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID, currency, AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
            // 给平台账户加钱
            int alter = accountInfoService.addBalance(accountInfoDTO, amount);
            if (alter <= 0) {
                log.error("服务商{}在充值订单{}中的分账获利失败！", ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID, orderId);
                throw new BaseException(SourceErrorType.SERVICE);
            }
            // 给服务商swd累加金额
            // todo 待兼容
//            int alertServiceProviderBalance = serviceProviderService.updateServiceProviderAccruingAmount(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID, amount, currency);
//            if (alertServiceProviderBalance <= 0) {
//                log.error("充值订单" + orderId + "分账失败！", new BaseException(SourceErrorType.SERVICE));
//                throw new BaseException(SourceErrorType.SERVICE);
//            }
            ProfitSharingConfigDTO profitSharingConfigDTO = profitSharingConfigService.buildDefaultConfig();
            // 生成服务商的分账详单
            ProfitSharingDetail detail = profitSharingDetailService.generateAndSaveOne(profitSharingConfigDTO, orderId, busTradeNo,
                    imei, amount, currency,profitSharingConfigDTO.getEntId(),profitSharingConfigDTO.getEntName());
            // 生成账户的收支明细
            accountInoutDetailService.generateAndSaveOne(accountInfoDTO.getId(), String.valueOf(detail.getId()), AccountInOutTypeEnum.IN, TradeTypeEnum.PROFIT_SHARING, amount);
            return;
        }
        //该企业（服务商）这个时段的配置信息
        List<ProfitSharingConfigVersion> configVersions = versionMapper.selectByServiceProviderIdTimeDesc(entId, time);
        if (CollUtil.isEmpty(configVersions)) {
            log.error("服务商配置有无，查询不到版本信息！企业（服务商）id为{}", entId);
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        ProfitSharingConfigVersion configVersion = configVersions.get(0);
        //不包含平台的分账配置
        Map<Long, ProfitSharingConfigVersion> configVersionMap = new HashMap<>();
        getProfitSharingConfigVersionLink(configVersion, time, configVersionMap);

        // 4.2 平台和企业（服务商）同时分账
        Collection<ProfitSharingConfigVersion> values = configVersionMap.values();
        // 计算出普通企业（服务商）的具体分账比例
        Map<Long, ProfitSharingConfigVersion> serviceProviderConfigMap = this.calcServiceProviderProfitProportionByVersion(new ArrayList<>(values));
        // 获取分账金额
        List<ServiceProviderProfitDO> serviceProviderProfitDOs = this.calcProfitByProportionByVersion(serviceProviderConfigMap, fixedCostProfitMap, amount,agentPrice, currency, orderId);
        // 将分账金额累加至企业（服务商）与平台账户中
        int alert = accountInfoService.addBalanceBatch(serviceProviderProfitDOs);
        if (alert <= 0) {
            log.error("充值订单" + orderId + "分账失败！", new BaseException(SourceErrorType.SERVICE));
            throw new BaseException(SourceErrorType.SERVICE);
        }
        // 将分账金额累加至企业（服务商）维度的累积金额中
        // todo 待兼容
//        int alertServiceProviderBalance = serviceProviderService.addServiceProviderTotalBalance(serviceProviderProfitDOs, currency);
//        if (alertServiceProviderBalance <= 0) {
//            log.error("充值订单" + orderId + "分账失败！", new BaseException(SourceErrorType.SERVICE));
//            throw new BaseException(SourceErrorType.SERVICE);
//        }
        // 生成分账详情
        List<ProfitSharingDetail> detailList = profitSharingDetailService.generateAndSaveBatch(serviceProviderProfitDOs, orderId,busTradeNo,
                imei, amount,enterprise.getEntId(),enterprise.getEntName());
        // 生成账户的收支明细
        accountInoutDetailService.generateAndSaveBatch(serviceProviderProfitDOs, detailList, AccountInOutTypeEnum.IN, TradeTypeEnum.PROFIT_SHARING);
    }

    private void getProfitSharingConfigVersionLink(ProfitSharingConfigVersion configVersion, Date time, Map<Long, ProfitSharingConfigVersion> outputMap) {
        outputMap.put(configVersion.getEntId(), configVersion);
        Long parentEntId = configVersion.getParentEntId();
        if (ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID.longValue() == parentEntId) {
            return;
        }
        List<ProfitSharingConfigVersion> profitSharingConfigVersions = versionMapper.selectByServiceProviderIdTimeDesc(parentEntId, time);
        if (CollUtil.isEmpty(profitSharingConfigVersions)) {
            return;
        }
        ProfitSharingConfigVersion item = profitSharingConfigVersions.get(0);
        getProfitSharingConfigVersionLink(item, time, outputMap);
    }

//    /**
//     * 根据系统分账配置信息获取经销商的分账比例
//     * @deprecated C端1.3版本废弃
//     * @param serviceProviderConfigList 分账配置信息
//     * @return  Map<Long, ProfitSharingConfigDTO>
//     */
//    @Deprecated
//    private Map<Long, ProfitSharingConfigDTO> calcServiceProviderProfitProportion(List<ProfitSharingConfigDTO> serviceProviderConfigList) {
//        if (CollUtil.isEmpty(serviceProviderConfigList)) {
//            return Collections.emptyMap();
//        }
//        // 只有swd平台获利时
//        if (1 == serviceProviderConfigList.size()
//                && ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID.equals(serviceProviderConfigList.get(0).getEntId())) {
//            return Collections.emptyMap();
//        }
//        // 计算经销商的分账比例
//        Map<Integer, ProfitSharingConfigDTO> levelConfigMap = serviceProviderConfigList.stream()
//                .collect(Collectors.toMap(ProfitSharingConfigDTO::getLevel, Function.identity(), (k, v) -> k));
//        Map<Long, ProfitSharingConfigDTO> resultMap = new HashMap<>(serviceProviderConfigList.size());
//        for (Map.Entry<Integer, ProfitSharingConfigDTO> entry : levelConfigMap.entrySet()) {
//            ProfitSharingConfigDTO sharingConfig = entry.getValue();
//            // 跳过swd平台的分账比例计算
//            if (ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID.equals(sharingConfig.getEntId())) {
//                continue;
//            }
//            // 获取其下级的服务商拥有比例
//            ProfitSharingConfigDTO subordinateConfig = levelConfigMap.get(sharingConfig.getLevel() + 1);
//            BigDecimal subordinateProportion = Objects.isNull(subordinateConfig) || Objects.isNull(subordinateConfig.getProportion()) ? BigDecimal.ZERO : subordinateConfig.getProportion();
//            // 计算其分账比例
//            BigDecimal proportion = Objects.isNull(sharingConfig.getProportion()) ? BigDecimal.ZERO : sharingConfig.getProportion();
//            BigDecimal profitProportion = proportion.subtract(subordinateProportion);
//            // 填充返回值
//            sharingConfig.setProportion(profitProportion);
//            resultMap.put(sharingConfig.getEntId(), sharingConfig);
//        }
//        return resultMap;
//    }

    /**
     * 根据系统分账配置信息获取经销商的分账比例
     *
     * @param configVersionList 分账配置信息
     * @return Map<Long, ProfitSharingConfigDTO>
     */
    private Map<Long, ProfitSharingConfigVersion> calcServiceProviderProfitProportionByVersion(List<ProfitSharingConfigVersion> configVersionList) {
        if (CollUtil.isEmpty(configVersionList)) {
            return Collections.emptyMap();
        }
        // 只有swd平台获利时
        if (1 == configVersionList.size()
                && ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID.equals(configVersionList.get(0).getEntId())) {
            return Collections.emptyMap();
        }
        // 计算经销商的分账比例
        Map<Integer, ProfitSharingConfigVersion> levelConfigMap = configVersionList.stream()
                .collect(Collectors.toMap(ProfitSharingConfigVersion::getLevel, Function.identity(), (k, v) -> k));
        Map<Long, ProfitSharingConfigVersion> resultMap = new HashMap<>(configVersionList.size());
        for (Map.Entry<Integer, ProfitSharingConfigVersion> entry : levelConfigMap.entrySet()) {
            ProfitSharingConfigVersion sharingConfig = entry.getValue();
            // 跳过swd平台的分账比例计算
            if (ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID.equals(sharingConfig.getEntId())) {
                continue;
            }
            // 获取其下级的企业（服务商）拥有比例
            ProfitSharingConfigVersion subordinateConfig = levelConfigMap.get(sharingConfig.getLevel() + 1);
            BigDecimal subordinateProportion = Objects.isNull(subordinateConfig) || Objects.isNull(subordinateConfig.getProportion()) ? BigDecimal.ZERO : subordinateConfig.getProportion();
            // 计算其分账比例
            BigDecimal proportion = Objects.isNull(sharingConfig.getProportion()) ? BigDecimal.ZERO : sharingConfig.getProportion();
            BigDecimal profitProportion = proportion.subtract(subordinateProportion);
            // 填充返回值
            sharingConfig.setProportion(profitProportion);
            resultMap.put(sharingConfig.getEntId(), sharingConfig);
        }
        return resultMap;
    }

//    /**
//     * 根据分账比例计算所有C端服务商的获利金额（向下取整，保留两位小数）
//     * 另：平台获利=充值总额-C端服务商获利金额 计算出平台的获利金额
//     * @deprecated C端1.3版本废弃
//     * @param serviceProviderConfigMap  服务商分账配置信息
//     * @param currency                  币种信息
//     * @return List<ServiceProviderProfitDO>
//     */
//    @Deprecated
//    private List<ServiceProviderProfitDO> calcProfitByProportion(Map<Long, ProfitSharingConfigDTO> serviceProviderConfigMap, BigDecimal totalAmount, String currency) {
//        if (Objects.isNull(serviceProviderConfigMap) || serviceProviderConfigMap.isEmpty()) {
//            return Collections.emptyList();
//        }
//        // 查询所有的分账账户信息
//        List<AccountInfoDTO> accountInfoDTOList = accountInfoService.selectProfitAccountBatch(serviceProviderConfigMap.keySet(), currency, AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
//        Map<Long, Long> serviceProviderIdAndAccountMap = accountInfoDTOList.stream().collect(Collectors.toMap(AccountInfoDTO::getEntId, AccountInfoDTO::getId, (k, v) -> k));
//        // 计算每个分账账户应得获利
//        BigDecimal serviceProviderTotalAmount = BigDecimal.ZERO; // 服务商总获利
//        BigDecimal serviceProviderTotalProportion = BigDecimal.ZERO; // 服务商总占比
//        List<ServiceProviderProfitDO> resultList = new ArrayList<>(serviceProviderConfigMap.size() + 1);
//        for (Map.Entry<Long, ProfitSharingConfigDTO> entry : serviceProviderConfigMap.entrySet()) {
//            // 服务商id
//            Long serviceProviderId = entry.getKey();
//            // 服务商的账户id
//            Long accountId = serviceProviderIdAndAccountMap.get(serviceProviderId);
//            // 服务商分账配置信息
//            ProfitSharingConfigDTO dto = entry.getValue();
//            // 服务商的名称
//            String serviceProviderName = dto.getEntName();
//            // 服务商的分账比例
//            BigDecimal proportion = dto.getProportion();
//            serviceProviderTotalProportion = serviceProviderTotalProportion.add(proportion);
//            // 分账总额
//            totalAmount = Objects.isNull(totalAmount) || totalAmount.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : totalAmount;
//            // 获利 = 分账总额 * 分账比例（保留两位小数向下取整）
//            BigDecimal profit = totalAmount.multiply(proportion).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//            serviceProviderTotalAmount = serviceProviderTotalAmount.add(profit);
//            // 构建do
//            ServiceProviderProfitDO providerProfitDO = new ServiceProviderProfitDO(serviceProviderId, serviceProviderName, profit, accountId, currency, proportion, dto.getBelongServiceId());
//            resultList.add(providerProfitDO);
//        }
//        // 计算平台获利
//        BigDecimal swdProfit = totalAmount.subtract(serviceProviderTotalAmount);
//        BigDecimal swdProportion = BigDecimal.valueOf(100).subtract(serviceProviderTotalProportion);
//        AccountInfoDTO accountInfoDTO = accountInfoService.selectProfitAccount(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID, currency, AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
//        ServiceProviderProfitDO swdProfitDO = new ServiceProviderProfitDO(
//                ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID
//                , ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_NAME
//                , swdProfit
//                , accountInfoDTO.getId()
//                , currency
//                , swdProportion
//                , ProfitSharingConstant.CONFIG_DEFAULT_BELONG_SERVICE_ID
//        );
//        resultList.add(swdProfitDO);
//        return resultList;
//    }

    /**
     * 根据企业（服务商）分账配置版本做分账计算出具体的金额
     * 另：平台获利=充值总额-C端服务商获利金额 计算出平台的获利金额
     * @param serviceProviderConfigMap 各个企业（服务商）的分账比例
     * @param fixedCostProfitMap 各个服务商的固定成本收益
     * @param amount 订单价格
     * @param agentPrice 最终代理价格
     * @param currency 币种
     * @param orderId 订单id
     * @return 服务商获利DO列表
     */
    private List<ServiceProviderProfitDO> calcProfitByProportionByVersion(Map<Long, ProfitSharingConfigVersion> serviceProviderConfigMap, Map<Long, BigDecimal> fixedCostProfitMap
            , BigDecimal amount,BigDecimal agentPrice, String currency, Long orderId) {
        if (Objects.isNull(serviceProviderConfigMap) || serviceProviderConfigMap.isEmpty()) {
            return Collections.emptyList();
        }
        //按比例分账的金额，（销售价格-最终代理价格）
        BigDecimal sharingPrice = amount.subtract(agentPrice);
        //判定服务商的分账配置和代理价格是否对应
        for (Map.Entry<Long, BigDecimal> entry : fixedCostProfitMap.entrySet()) {
            Long serviceProviderId = entry.getKey();
            ProfitSharingConfigVersion configVersion = serviceProviderConfigMap.get(serviceProviderId);
            if (configVersion == null) {
                log.error("充值订单 {} 分账失败！原因：代理配置和分账配置无法对应！", orderId);
                throw new BaseException(SourceErrorType.SERVICE);
            }
        }

        // 查询所有的分账账户信息
        List<AccountInfoDTO> accountInfoDTOList = accountInfoService.selectProfitAccountBatch(serviceProviderConfigMap.keySet(), currency, AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
        Map<Long, Long> serviceProviderIdAndAccountMap = accountInfoDTOList.stream().collect(Collectors.toMap(AccountInfoDTO::getEntId, AccountInfoDTO::getId, (k, v) -> k));
        // 计算每个分账账户应得获利
        BigDecimal serviceProviderTotalAmount = BigDecimal.ZERO; // 服务商总获利
        BigDecimal serviceProviderTotalProportion = BigDecimal.ZERO; // 服务商总占比
        List<ServiceProviderProfitDO> resultList = new ArrayList<>(serviceProviderConfigMap.size() + 1);
        for (Map.Entry<Long, ProfitSharingConfigVersion> entry : serviceProviderConfigMap.entrySet()) {
            // 企业（服务商）id
            Long serviceProviderId = entry.getKey();
            // 企业（服务商）的账户id
            Long accountId = serviceProviderIdAndAccountMap.get(serviceProviderId);
            // 企业（服务商）分账配置信息
            ProfitSharingConfigVersion versionBo = entry.getValue();
            // 企业（服务商）的名称
            String serviceProviderName = versionBo.getEntName();
            // 企业（服务商）的分账比例
            BigDecimal proportion = versionBo.getProportion();
            serviceProviderTotalProportion = serviceProviderTotalProportion.add(proportion);
            // 分账总额
            sharingPrice = Objects.isNull(sharingPrice) || sharingPrice.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : sharingPrice;

            // 代理商收益=【（最终销售价-最终销售层级代理价）x 代理商比例】 + 【下级代理价 - 自己的代理价】
            BigDecimal fixedCostProfit = fixedCostProfitMap.get(serviceProviderId);
            BigDecimal profit = sharingPrice.multiply(proportion).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN).add(fixedCostProfit);
            serviceProviderTotalAmount = serviceProviderTotalAmount.add(profit);
            // 构建do
            ServiceProviderProfitDO providerProfitDO = new ServiceProviderProfitDO(serviceProviderId, serviceProviderName, profit, accountId, currency, proportion, versionBo.getBelongServiceId());
            resultList.add(providerProfitDO);
        }
        // 计算平台获利
        BigDecimal swdProfit = amount.subtract(serviceProviderTotalAmount);
        BigDecimal swdProportion = BigDecimal.valueOf(100).subtract(serviceProviderTotalProportion);
        AccountInfoDTO accountInfoDTO = accountInfoService.selectProfitAccount(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID, currency, AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
        ServiceProviderProfitDO swdProfitDO = new ServiceProviderProfitDO(
                ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID
                , ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_NAME
                , swdProfit
                , accountInfoDTO.getId()
                , currency
                , swdProportion
                , ProfitSharingConstant.CONFIG_DEFAULT_BELONG_SERVICE_ID
        );
        resultList.add(swdProfitDO);
        return resultList;
    }

    /***
     * 对所选卡号进行加锁30秒
     * @param orderId 订单号
     * @param uuid    加锁的value值 ， 这里取uuid，每个线程为卡号加锁都有唯一的标识符，释放的时候需要带上唯一标识符才可以释放
     * @return
     */
    private boolean tryLock(String orderId, String uuid) {
        log.info(" uuid 加锁 {} ", uuid);
        if (redisService.setNx(RedisConstant.ORDER_PROFIT_LOCK + orderId, uuid, 30, TimeUnit.SECONDS)) {
            //加锁成功
            log.info("订单 {} 加锁成功", orderId);
            return true;
        } else {
            log.info("订单 {} 加锁失败", orderId);
            return false;
        }
    }

    /***
     * 释放所选卡号的锁
     * @param orderId 卡号
     * @param uuid 加锁唯一标识，判断uuid是否一致， 一致则释放锁，表示锁为当前线程加锁，可以释放，其他线程的不能释放当前线程获取的锁，当前线程也无法释放其他线程获取的锁
     * @return
     */
    private void releaseLock(String orderId, String uuid) {
        log.info(" uuid 释放锁 {} ", uuid);
        String value = redisService.get(RedisConstant.ORDER_PROFIT_LOCK + orderId);
        if (uuid.equals(value)) {
            redisService.del(RedisConstant.ORDER_PROFIT_LOCK + orderId);
            log.info("订单 {} 释放锁成功", orderId);
        }
    }

}
