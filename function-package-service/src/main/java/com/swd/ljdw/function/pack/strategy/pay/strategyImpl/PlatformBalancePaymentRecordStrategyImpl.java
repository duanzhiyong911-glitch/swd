package com.swd.ljdw.function.pack.strategy.pay.strategyImpl;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetail;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoneyTwo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.commons.constant.AccountConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.constant.ProfitSharingConstant;
import com.swd.ljdw.function.pack.constant.ProviderOrderStatusConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PaymentRecordDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PlatformPaymentDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ProviderOrderCreateDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientPayment;
import com.swd.ljdw.function.pack.mapper.core.ClientPaymentMapper;
import com.swd.ljdw.function.pack.service.ClientGiftDeviceRecordService;
import com.swd.ljdw.function.pack.service.IClientServiceProviderOrderService;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.function.pack.service.ServiceProviderService;
import com.swd.ljdw.function.pack.service.feign.AccountInfoService;
import com.swd.ljdw.function.pack.service.feign.AccountInoutDetailService;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.service.feign.UserService;
import com.swd.ljdw.function.pack.strategy.pay.OrderStrategy;
import com.swd.ljdw.function.pack.strategy.pay.PaymentRecordStrategy;
import com.swd.ljdw.function.pack.strategy.pay.PaymentStrategy;
import com.swd.ljdw.function.pack.strategy.pay.common.PaymentCommonServiceImpl;
import com.swd.ljdw.function.pack.util.RedisUtil;
import com.swd.ljdw.function.pack.util.RedissonUtils;
import com.swd.ljdw.user.entity.pojo.profit.RemoteAccountInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class PlatformBalancePaymentRecordStrategyImpl implements OrderStrategy<ProviderOrderCreateDTO>, PaymentStrategy<PlatformPaymentDTO>, PaymentRecordStrategy<PaymentRecordDTO> {

    @Value("${sms.enable:false}")
    private Boolean smsEnable;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RedissonUtils redissonUtils;
    @Autowired
    private UserService userService;
    @Autowired
    private ClientPaymentMapper clientPaymentMapper;
    @Autowired
    private ServiceProviderService serviceProviderService;
    @Autowired
    private PaymentCommonServiceImpl wechatPaymentCommonServiceImpl;
    @Autowired
    private AccountInfoService accountInfoService;
    @Autowired
    private AccountInoutDetailService accountInoutDetailService;
    @Autowired
    private IClientServiceProviderOrderService serviceProviderOrderService;
    @Autowired
    private ClientGiftDeviceRecordService clientGiftDeviceRecordService;
    @Autowired
    private EnterpriseService enterpriseService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public JsonResult<Map<String, String>> createOrder(ProviderOrderCreateDTO providerOrderCreateDTO) {
        // 前置校验
        wechatPaymentCommonServiceImpl.preCheck(providerOrderCreateDTO);
        // 保存订单
        Long orderId = wechatPaymentCommonServiceImpl.saveOrder(providerOrderCreateDTO);
        //生成设备信息记录
        clientGiftDeviceRecordService.generateDeviceInfo(providerOrderCreateDTO, orderId);
        HashMap<String, String> map = new HashMap<>();
        map.put("orderId", String.valueOf(orderId));
        return JsonResponseUtil.succ(map);
    }

    @Override
    public Integer getPayType() {
        return PayTypeConstant.PLATFORM_BALANCE;
    }

    /**
     * 平台余额支付无需走此接口，此接口逻辑已放在支付接口中
     *
     * @param platformPaymentRecordDTO
     * @return
     */
    @Override
    public JsonResult createPaymentRecord(PaymentRecordDTO platformPaymentRecordDTO) {
        // 检查订单
        ClientServiceProviderOrder orderInfo = wechatPaymentCommonServiceImpl.checkServiceProviderOrder(platformPaymentRecordDTO.getOrderId());
        Long orderId = platformPaymentRecordDTO.getOrderId();
        Integer payType = platformPaymentRecordDTO.getPayType();
        // 保存支付记录
        wechatPaymentCommonServiceImpl.savePaymentRecord(orderId, payType, orderInfo.getAmount());
        HashMap<String, String> map = new HashMap<>();
        map.put("orderId", String.valueOf(orderId));
        return JsonResponseUtil.succ(map);
    }


    @Override
    public JsonResult payment(PlatformPaymentDTO platformPaymentDTO) {
        // 支付前置校验
        paymentPreCheck(platformPaymentDTO);
        // 扣除余额并生成收支明细
        PlatformBalancePaymentRecordStrategyImpl bean = ApplicationContextUtils.getBean(PlatformBalancePaymentRecordStrategyImpl.class);
        bean.generateIncomeAndExpenditureDetails(platformPaymentDTO);
        // 异步发货
        serviceProviderOrderService.serviceProviderOrderShip(platformPaymentDTO.getBusTradeNo());
        return JsonResponseUtil.succ("支付成功");
    }

    /**
     * 支付前置校验
     *
     * @param platformPaymentDTO
     */
    private void paymentPreCheck(PlatformPaymentDTO platformPaymentDTO) {
        Long entId = platformPaymentDTO.getEntId();
        EnterpriseDTO enterpriseDTO = enterpriseService.getByEntId(entId);
        if (Objects.isNull(enterpriseDTO)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 验证码错误（通过手机号验证）
        if (smsEnable) {
            String cacheVerificationCode = redisService.get(RedisUtil.getSmsUuidKey(platformPaymentDTO.getUuid(), platformPaymentDTO.getPhone()));
            if (CharSequenceUtil.isBlank(cacheVerificationCode) || !cacheVerificationCode.equals(platformPaymentDTO.getVerificationCode())) {
                throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
            }
        }
        // 检查订单
        ClientServiceProviderOrder orderInfo = wechatPaymentCommonServiceImpl.checkServiceProviderOrder(platformPaymentDTO.getOrderId());
        // 剩余赠送次数校验
        List<String> deviceIdLists = orderInfo.getDeviceIdLists();
        wechatPaymentCommonServiceImpl.giftCountCheck(entId, deviceIdLists);

        // 判断订单是否完成
        if (orderInfo.getStatus().equals(ProviderOrderStatusConstant.COMPLETED)) {
            throw new BaseException(DetailedErrorType.REPEAT_REQUEST);
        }
        Long payId = null;
        // 判断是否生成支付记录
        if (Objects.isNull(orderInfo.getPayId())) {
            payId = wechatPaymentCommonServiceImpl.savePaymentRecord(platformPaymentDTO.getOrderId(),
                    platformPaymentDTO.getPayType(), orderInfo.getAmount());
        } else {
            payId = orderInfo.getPayId();
        }

        // 填充属性
        platformPaymentDTO.setDeduction(Long.valueOf(deviceIdLists.size()));
        platformPaymentDTO.setAmount(orderInfo.getAmount());
        platformPaymentDTO.setPayId(payId);
        platformPaymentDTO.setBusTradeNo(orderInfo.getBusTradeNo());
    }

    /**
     * 检查账户
     *
     * @param serviceProviderId
     * @param amount
     * @param currency
     */
    private void checkAccount(Long serviceProviderId, BigDecimal amount, String currency) {
        // 当账户余额小于价格时，提示账户余额不足
        RemoteAccountInfoDTO availableAccount = accountInfoService.getAvailableAccount(serviceProviderId, currency);
        if (Objects.isNull(availableAccount)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (amount.compareTo(availableAccount.getBalance()) > 0) {
            log.error("账户余额不足，账户id：{}", availableAccount.getId());
            throw new BaseException(DetailedErrorType.INSUFFICIENT_BALANCE);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void generateIncomeAndExpenditureDetails(PlatformPaymentDTO platformPaymentDTO) {
        Long entId = platformPaymentDTO.getEntId();
        try {
            getLock(entId);
            //校验余额
            checkAccount(entId, platformPaymentDTO.getAmount(),
                    platformPaymentDTO.getCurrency());
            // 获取可用账户
            RemoteAccountInfoDTO availableAccount = accountInfoService.getAvailableAccount(
                    entId,
                    platformPaymentDTO.getCurrency());
            if (Objects.isNull(availableAccount)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            // 更新支付记录状态
            LambdaUpdateWrapper<ClientPayment> updateWrapper = Wrappers.lambdaUpdate(ClientPayment.class);
            updateWrapper.set(ClientPayment::getStatus, PayStatusConstant.PAY_YES)
                    .set(ClientPayment::getPayTime, DateTimeUtil.getUTCDate())
                    .set(ClientPayment::getTradeNo, platformPaymentDTO.getBusTradeNo())
                    .set(ClientPayment::getOutTradeNo, platformPaymentDTO.getBusTradeNo())
                    .eq(ClientPayment::getPayId, platformPaymentDTO.getPayId());
            int paymentUpdate = clientPaymentMapper.update(null, updateWrapper);
            if (paymentUpdate <= 0) {
                log.error("修改支付记录状态失败！");
                throw new BaseException(DetailedErrorType.BUSINESS_DATA_INCONSISTENT);
            }
            // 更新服务商订单状态
            LambdaUpdateWrapper<ClientServiceProviderOrder> providerOrderUpdateWrapper = Wrappers.lambdaUpdate(ClientServiceProviderOrder.class);
            providerOrderUpdateWrapper.set(ClientServiceProviderOrder::getStatus, ProviderOrderStatusConstant.COMPLETED)
                    .eq(ClientServiceProviderOrder::getPayId, platformPaymentDTO.getPayId());
            boolean providerOrderUpdate = serviceProviderOrderService.update(null, providerOrderUpdateWrapper);
            if (!providerOrderUpdate) {
                log.error("修改企业（服务商）订单状态失败！");
                throw new BaseException(DetailedErrorType.BUSINESS_DATA_INCONSISTENT);
            }

            // 生成收支明细
            BigDecimal balance = availableAccount.getBalance().subtract(platformPaymentDTO.getAmount());
            RemoteAccountInoutDetail accountInoutDetail = new RemoteAccountInoutDetail();
            accountInoutDetail.setId(snowflakeId());
            accountInoutDetail.setBalance(balance);
            accountInoutDetail.setAmount(platformPaymentDTO.getAmount());
            accountInoutDetail.setAccountId(availableAccount.getId());
            accountInoutDetail.setAccountName(availableAccount.getName());
            accountInoutDetail.setCurrency(platformPaymentDTO.getCurrency());
            accountInoutDetail.setPayId(platformPaymentDTO.getPayId());
            accountInoutDetail.setInOutType(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT);
            accountInoutDetail.setTradeType(AccountConstant.TradeTypeEnum.OUT_GIVE_PACKAGE.getTradeType());
            // 生成收支明细并对服务商账户余额进行操作
            RemoteAccountInoutDetailAndMoneyTwo inoutDetailAndMoneyTwo = new RemoteAccountInoutDetailAndMoneyTwo();
            RemoteAccountInoutDetailAndMoney serviceProviderInoutDetailAndMoney = new RemoteAccountInoutDetailAndMoney();
            serviceProviderInoutDetailAndMoney.setRemoteAccountInoutDetail(accountInoutDetail);
            serviceProviderInoutDetailAndMoney.setAmount(platformPaymentDTO.getAmount());
            serviceProviderInoutDetailAndMoney.setAccountId(availableAccount.getId());
            // 设置服务商收支明细信息
            inoutDetailAndMoneyTwo.setServiceProviderInoutDetailAndMoney(serviceProviderInoutDetailAndMoney);

            // 查询平台可用账户信息
            RemoteAccountInfoDTO platformAccount = accountInfoService.getAvailableAccount(1L,
                    platformPaymentDTO.getCurrency());
            BigDecimal platformBalance = platformAccount.getBalance().add(platformPaymentDTO.getAmount());
            // 平台账户生成收支明细
            RemoteAccountInoutDetail platformAccountInoutDetail = new RemoteAccountInoutDetail();
            platformAccountInoutDetail.setId(snowflakeId());
            platformAccountInoutDetail.setBalance(platformBalance);
            platformAccountInoutDetail.setAmount(platformPaymentDTO.getAmount());
            platformAccountInoutDetail.setAccountId(platformAccount.getId());
            platformAccountInoutDetail.setAccountName(platformAccount.getName());
            platformAccountInoutDetail.setCurrency(platformPaymentDTO.getCurrency());
            platformAccountInoutDetail.setPayId(platformPaymentDTO.getPayId());
            platformAccountInoutDetail.setInOutType(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
            platformAccountInoutDetail.setTradeType(AccountConstant.TradeTypeEnum.IN_GIVE_PACKAGE.getTradeType());
            // 生成收支明细并对平台账户余额进行操作
            RemoteAccountInoutDetailAndMoney platformInoutDetailAndMoney = new RemoteAccountInoutDetailAndMoney();
            platformInoutDetailAndMoney.setAmount(platformPaymentDTO.getAmount());
            platformInoutDetailAndMoney.setAccountId(platformAccount.getId());
            platformInoutDetailAndMoney.setRemoteAccountInoutDetail(platformAccountInoutDetail);
            // 设置平台收支明细信息
            inoutDetailAndMoneyTwo.setPlatformInoutDetailAndMoney(platformInoutDetailAndMoney);
            int res = accountInoutDetailService.generateIncomeDetailsAndMoneyOptTwo(inoutDetailAndMoneyTwo);
            if (res > 0) {
                log.error("账户余额操作成功，收支明细生成成功");
            }

            // 扣除剩余赠送次数
            Long giftDegree = wechatPaymentCommonServiceImpl.subGiftInfo(entId, platformPaymentDTO.getDeduction());
            if (Objects.nonNull(giftDegree)) {
                log.info("扣除企业（服务商）：{} 赠送次数：{}成功！", entId, platformPaymentDTO.getDeduction());
            } else {
                log.error("扣除企业（服务商）：{} 赠送次数失败", entId);
            }
        } catch (Exception e) {
            log.error("支付异常，账户,收支明细回滚处理...");
            e.printStackTrace();
            throw new BaseException(SourceErrorType.SERVICE);
        } finally {
            unLock(entId);
        }
    }


    public void getLock(Long accountId) {
        String lockKey = RedisConstant.WITHDRAW_LOCK_PREFIX + accountId;
        Boolean lockFlag = redissonUtils.tryLockWithDog(lockKey);
        while (!lockFlag) {
            //  尝试重新获取锁
            log.info("获取锁失败，重新获取锁：{}", lockKey);
            lockFlag = redissonUtils.tryLockWithDog(lockKey);
        }
    }

    public void unLock(Long accountId) {
        String lockKey = RedisConstant.WITHDRAW_LOCK_PREFIX + accountId;
        redissonUtils.unlock(lockKey);
    }

}
