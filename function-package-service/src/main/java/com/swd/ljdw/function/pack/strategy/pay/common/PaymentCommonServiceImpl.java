package com.swd.ljdw.function.pack.strategy.pay.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.OnSaleConstant;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.ProviderOrderStatusConstant;
import com.swd.ljdw.function.pack.convertor.PackageConvertor;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.*;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ProviderOrderCreateDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.GiftInfoVO;
import com.swd.ljdw.function.pack.mapper.core.ClientPaymentMapper;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.service.impl.ClientPackageServiceImpl;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentCommonServiceImpl implements PaymentCommonService<ProviderOrderCreateDTO> {

    private final MQProducer mqProducer;
    private final ClientPaymentMapper clientPaymentMapper;
//    private final UserService userService;
    private final ClientPackageServiceImpl packageServiceImpl;
    private final CarService carService;
//    private final ServiceProviderService serviceProviderService;
    private final ClientOrderPackageLogService clientOrderPackageLogService;
    private final ClientOrderPackageFunctionRuleLogService clientOrderPackageFunctionRuleLogService;
    private final ClientPackageAgentConfigService clientPackageAgentConfigService;
    private final ClientPackageAgentConfigLogService clientPackageAgentConfigLogService;

    private final IClientServiceProviderOrderService serviceProviderOrderService;
    private final EnterpriseService enterpriseService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveOrder(ProviderOrderCreateDTO providerOrderCreateDTO) {
        BigDecimal amount = new BigDecimal(providerOrderCreateDTO.getAmount());

        Long orderId = snowflakeId();
        String busTradeNo = String.valueOf(snowflakeId());
        // 保存套餐日志
        Long packLogId = savePackageLog(providerOrderCreateDTO, orderId);

        ClientServiceProviderOrder providerOrder = new ClientServiceProviderOrder();
        providerOrder.setId(orderId);
        providerOrder.setPayUserAccount(providerOrderCreateDTO.getPayUserAccount());
        providerOrder.setPayUserId(providerOrderCreateDTO.getEntId());
        providerOrder.setPayUserName(providerOrderCreateDTO.getPayUserName());
        providerOrder.setDeviceIdList(providerOrderCreateDTO.getCarIds());
        providerOrder.setOrderType(1);
        providerOrder.setEquipmentCount(providerOrderCreateDTO.getEquipmentCount());
        providerOrder.setPackId(providerOrderCreateDTO.getPackId());
        providerOrder.setPackLogId(packLogId);
        providerOrder.setPackType(providerOrderCreateDTO.getPackType());
        providerOrder.setPackName(providerOrderCreateDTO.getPackName());
        providerOrder.setBusTradeNo(busTradeNo);
        providerOrder.setAmount(amount);
        providerOrder.setStatus(ProviderOrderStatusConstant.UNPAID);
        providerOrder.setIsShip(0);
        providerOrder.setIsReship(0);
        providerOrder.setCreateTime(DateTimeUtil.getUTCDate());
        providerOrder.setUpdateTime(DateTimeUtil.getUTCDate());
        boolean save = serviceProviderOrderService.save(providerOrder);
        if (save) {
            // 下发mq消息
            mqProducer.sendPackageGiveawayOrderExpireToQueue(RocketMQConstant.TOPIC_CLIENT_PACKAGE_GIVEAWAY_ORDER_EXPIRE, String.valueOf(orderId));
            log.info("保存订单信息成功");
        }
        return orderId;
    }

    @Override
    public void preCheck(ProviderOrderCreateDTO createDTO) {
        Long entId = createDTO.getEntId();
        EnterpriseDTO enterpriseDTO = enterpriseService.getByEntId(entId);
        if (Objects.isNull(enterpriseDTO)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        // 校验套餐
        LambdaQueryWrapper<ClientPackage> queryWrapper = Wrappers.lambdaQuery(ClientPackage.class);
        queryWrapper.eq(ClientPackage::getPackId, createDTO.getPackId());
        ClientPackage aClientPackage = packageServiceImpl.getOne(queryWrapper);
        if (Objects.isNull(aClientPackage)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        // 剩余赠送次数校验
        List<String> deviceIdLists = createDTO.getDeviceIdLists();
        giftCountCheck(entId, deviceIdLists);

        // 设备权限校验
        Set<Long> deviceIds = deviceCorrelationCheck(entId, deviceIdLists);

        // 属性填充
        createDTO.setPayUserName(enterpriseDTO.getEntName());
        createDTO.setPayUserAccount(enterpriseDTO.getEntName());
        createDTO.setPackName(aClientPackage.getPackName());
        createDTO.setPackType(aClientPackage.getPackType());
        createDTO.setEquipmentCount(deviceIdLists.size());
        createDTO.setCarIds(deviceIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long savePaymentRecord(Long orderId, Integer payType, BigDecimal amount) {
        // 生成支付记录
        Long payId = snowflakeId();
        ClientPayment insertClientPayment = new ClientPayment();
        insertClientPayment.setPayId(payId);
        insertClientPayment.setAmount(amount);
        insertClientPayment.setStatus(PayStatusConstant.PAY_NOT);
        insertClientPayment.setType(payType);
        insertClientPayment.setCreateTime(DateTimeUtil.getUTCDate());
        insertClientPayment.setUpdateTime(DateTimeUtil.getUTCDate());
        int res = clientPaymentMapper.insert(insertClientPayment);
        if (res > 0) {
            log.info("保存支付信息成功");
        }
        // 更新订单支付id
        LambdaUpdateWrapper<ClientServiceProviderOrder> providerOrderUpdateWrapper = Wrappers.lambdaUpdate(ClientServiceProviderOrder.class);
        providerOrderUpdateWrapper
                .set(ClientServiceProviderOrder::getPayId, payId)
                .eq(ClientServiceProviderOrder::getId, orderId);
        boolean providerOrderUpdate = serviceProviderOrderService.update(null, providerOrderUpdateWrapper);
        if (providerOrderUpdate) {
            log.info("更新订单信息成功");
        }
        return payId;
    }

    /**
     * 设备相关校验
     *
     * @param entId
     * @param deviceIdLists
     */
    public Set<Long> deviceCorrelationCheck(Long entId, List<String> deviceIdLists) {
        Set<Long> deviceIds = new HashSet<>();
        // 设备校验
        if (!CollectionUtils.isEmpty(deviceIdLists)) {
            if (deviceIdLists.stream().distinct().count() != deviceIdLists.size()) {
                log.error("存在重复的IMEI号！");
                throw new BaseException(DetailedErrorType.REPEAT_PARAM);
            }
            deviceIdLists.forEach(imei -> {
                CarDto car = carService.getByImei(imei);
                // 当设备号系统中不存在时，则提示设备号不存在；
                if (Objects.isNull(car)) {
                    log.error("设备id:{}不存在", imei);
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }

                Integer clientServiceStatus = car.getClientServiceStatus();
                if (Objects.isNull(clientServiceStatus) || clientServiceStatus.compareTo(0) == 0){
                    log.error("无法给非C端设备赠送套餐,设备id:{}", imei);
                    throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
                }

                // 当设备号存在不属于本级企业，则提示存在不属于你的设备；
                if (!car.getEntId().equals(entId)) {
                    log.error("存在设备id:{} 不属于企业 {} 的设备", imei, entId);
                    throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
                }
                deviceIds.add(car.getCarId());
            });
        }
        return deviceIds;
    }

    /**
     * 赠送次数校验
     *
     * @param entId
     * @param deviceIdList
     */
    public void giftCountCheck(Long entId, List<String> deviceIdList) {
        // 获取用户赠送次数
        GiftInfoVO giftInfo = serviceProviderOrderService.getGiftInfo(entId);

        if (deviceIdList.size() > 50) {
            log.error("设备数量超过50个！");
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }

        if (deviceIdList.size() > giftInfo.getRemainGiftCount()) {
            log.error("设备数量大于剩余次数！");
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
    }

    /**
     * 减剩余赠送次数
     *
     * @param entId
     * @param stepNumber
     * @return
     */
    public Long subGiftInfo(Long entId, Long stepNumber) {
        Long res = serviceProviderOrderService.subGiftInfo(entId, stepNumber);
        return res;
    }

    /**
     * 新增余赠送次数
     *
     * @param entId
     * @param stepNumber
     * @return
     */
    public Long addGiftInfo(Long entId, Long stepNumber) {
        Long res = serviceProviderOrderService.addGiftInfo(entId, stepNumber);
        return res;
    }

    /**
     * 保存套餐日志相关记录
     *
     * @param providerOrderCreateDTO
     * @param orderId
     * @return
     */
    @Transactional
    public Long savePackageLog(ProviderOrderCreateDTO providerOrderCreateDTO, Long orderId) {
        // 保存套餐代理日志
        LambdaQueryWrapper<ClientPackageAgentConfig> query = Wrappers.lambdaQuery();
        query = query.eq(ClientPackageAgentConfig::getEntId, providerOrderCreateDTO.getEntId())
                .eq(ClientPackageAgentConfig::getPackId, providerOrderCreateDTO.getPackId())
                .eq(ClientPackageAgentConfig::getOnSale, OnSaleConstant.ON);
        ClientPackageAgentConfig clientPackageAgentConfig = clientPackageAgentConfigService.getOne(query);
        if (Objects.isNull(clientPackageAgentConfig)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 保存套餐日志
        LambdaQueryWrapper<ClientPackage> queryWrapper = Wrappers.lambdaQuery(ClientPackage.class);
        queryWrapper.eq(ClientPackage::getPackId, providerOrderCreateDTO.getPackId());
        ClientPackage aClientPackage = packageServiceImpl.getOne(queryWrapper);
        if (Objects.isNull(aClientPackage)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        ClientOrderPackageLog customPackageLog = PackageConvertor.INSTANCE.generatePackageLog(aClientPackage, clientPackageAgentConfig);
        ClientPackageAgentConfigLog clientPackageAgentConfigLog = new ClientPackageAgentConfigLog();
        BeanUtils.copyProperties(clientPackageAgentConfig, clientPackageAgentConfigLog);
        clientPackageAgentConfigLog.setOrderId(orderId);
        boolean agentLogKeeping = clientPackageAgentConfigLogService.save(clientPackageAgentConfigLog);
        if (agentLogKeeping) {
            log.info("保存代理日志记录成功");
        }
        boolean packageLogKeeping = clientOrderPackageLogService.save(customPackageLog);
        if (packageLogKeeping) {
            log.info("保存套餐日志记录成功");
        }
        // 保存套餐增值服务日志
        clientOrderPackageFunctionRuleLogService.saveFunctionRuleLog(providerOrderCreateDTO.getPackId(), customPackageLog);
        return customPackageLog.getId();
    }


    /**
     * 服务商订单校验
     *
     * @param orderId
     * @return
     */
    @NotNull
    public ClientServiceProviderOrder checkServiceProviderOrder(Long orderId) {
        LambdaQueryWrapper<ClientServiceProviderOrder> queryWrapper = Wrappers.lambdaQuery(ClientServiceProviderOrder.class);
        queryWrapper.eq(ClientServiceProviderOrder::getId, orderId);
        ClientServiceProviderOrder orderInfo = serviceProviderOrderService.getOne(queryWrapper);
        if (Objects.isNull(orderInfo)) {
            log.error("订单不存在,id:{}", orderId);
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return orderInfo;
    }
}
