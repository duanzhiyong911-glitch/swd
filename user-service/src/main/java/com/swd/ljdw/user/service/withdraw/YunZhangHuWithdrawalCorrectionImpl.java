package com.swd.ljdw.user.service.withdraw;


import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.*;
import com.swd.ljdw.user.entity.pojo.YzhCallBack;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.entity.pojo.withdraw.GetOrderResponse;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuEleReceiptFileDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuGetOrderDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuReceiptFileResponse;
import com.swd.ljdw.user.enums.AccountTypeEnum;
import com.swd.ljdw.user.enums.TradeTypeEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.WithdrawalsDetailMapper;
import com.swd.ljdw.user.service.IAccountInfoService;
import com.swd.ljdw.user.service.IAccountInoutDetailService;
import com.swd.ljdw.user.service.IServiceProviderService;
import com.swd.ljdw.user.service.impl.WithdrawalsDetailServiceImpl;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Objects;
import java.util.TimeZone;

@Slf4j
@Service
public class YunZhangHuWithdrawalCorrectionImpl implements YunZhangHuAbstractWithdrawalCallBackStrategy {

    private static final String success = "SUCCESS";

    private static final String fail = "FAIL";

    @Autowired
    private YunZhangHuWithdrawImpl yunZhangHuwithdrawImpl;

    @Autowired
    private WithdrawalsDetailServiceImpl withdrawalsDetailServiceImpl;

    @Autowired
    private IAccountInoutDetailService accountInoutDetailServiceImpl;

    @Autowired
    private IAccountInfoService iAccountInfoService;

    @Autowired
    private IServiceProviderService iServiceProviderService;

    @Autowired
    private WithdrawalCommonServiceImpl withdrawalCommonServiceImpl;

    @Autowired
    private WithdrawalsDetailMapper withdrawalsDetailMapper;


    @Override
    public String callbackNotification(YzhCallBack callBack) {
        WithdrawalsDetail updateWithdrawalsDetail = new WithdrawalsDetail();
        updateWithdrawalsDetail.setBusTradeNo(callBack.getBusTradeNo());

        String finishedTime = callBack.getFinishedTime();
        // 解析回调时间为 Date 对象
        DateTime localTime = DateUtil.parse(finishedTime, "yyyy-MM-dd HH:mm:ss");
        // 将 localTime 转换为 UTC 时间
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String utcTime = dateFormat.format(localTime);
        DateTime withdrawalsTime = DateUtil.parse(utcTime);

        updateWithdrawalsDetail.setWithdrawalsTime(withdrawalsTime);
        updateWithdrawalsDetail.setWithdrawalsOrderId(callBack.getOrderId());
        YunZhangHuWithdrawalCorrectionImpl bean = ApplicationContextUtils.getBean(YunZhangHuWithdrawalCorrectionImpl.class);

        // 查询提现详单
        WithdrawalsDetail withdrawalsDetail = withdrawalsDetailServiceImpl.selectBybusTradeNo(callBack.getBusTradeNo());

        // 查询可用账户信息
        LambdaQueryWrapper<AccountInfo> accountInfoWrapper = Wrappers.lambdaQuery(AccountInfo.class);
        accountInfoWrapper.eq(AccountInfo::getId, withdrawalsDetail.getAccountId());
        accountInfoWrapper.eq(AccountInfo::getDeleted, 0);
        AccountInfo accountInfo = iAccountInfoService.getOne(accountInfoWrapper);
        // 查询服务商信息
        ServiceProviderDTO serviceProviderDTO = iServiceProviderService.selectByBisUserId(withdrawalsDetail.getBisUserId());
        callBack.setServiceProviderId(serviceProviderDTO.getId());
        callBack.setCurrency(accountInfo.getCurrency());
        callBack.setAvailableAccountId(accountInfo.getId());

        try {
            withdrawalCommonServiceImpl.getLock(callBack.getServiceProviderId());

            WithdrawalsDetail checkRepetition = withdrawalsDetailServiceImpl.selectByOrderId(callBack.getOrderId());
            if (!Objects.isNull(checkRepetition) && callBack.getSendNotify().equals(checkRepetition.getStatus())) {
                log.warn("订单状态已更新，无需重复更新：{}", JSON.toJSON(callBack));
                return success;
            }

            // 查询冻结账户信息
            AccountInfoDTO freezeAccountInfo = iAccountInfoService.selectProfitAccount(callBack.getServiceProviderId(),
                    callBack.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_FREEZE);
            callBack.setFrozenAccountId(freezeAccountInfo.getId());

            // 提现成功
            if (callBack.getSendNotify().equals(WithdrawalStatusEnum.SUCCESSFUL_WITHDRAWAL.getStatus())) {
                // 提现成功处理
                bean.withdrawalSuccessfulHandler(callBack, updateWithdrawalsDetail, withdrawalsDetail);
            }
            // 提现失败
            if (callBack.getSendNotify().equals(WithdrawalStatusEnum.WITHDRAWAL_FAILURE.getStatus())) {
                // 提现失败处理逻辑
                bean.withdrawalFailureHandler(callBack, updateWithdrawalsDetail, withdrawalsDetail);
            }
            // 退汇
            if (callBack.getSendNotify().equals(WithdrawalStatusEnum.RETURN_REMITTANCE.getStatus())) {
                // 退汇处理逻辑
                bean.returnRemittanceHandler(callBack, updateWithdrawalsDetail, withdrawalsDetail);
            }
        } finally {
            withdrawalCommonServiceImpl.unLock(callBack.getServiceProviderId());
        }
        return success;
    }


    /**
     * 提现失败
     * 提现失败：生成两笔收支明细，一个是提现失败到账解冻，另一个是提现失败账手续费解冻
     * 同事
     *
     * @param callBack
     */
    @Transactional(rollbackFor = Exception.class)
    public void withdrawalFailureHandler(YzhCallBack callBack, WithdrawalsDetail updateWithdrawalsDetail, WithdrawalsDetail withdrawalsDetail) {
        log.info("========================业务订单号：{}提现失败处理====================================", callBack.getBusTradeNo());
        // 到账金额
        BigDecimal amount = new BigDecimal(callBack.getPay());
        // 手续费
        BigDecimal serviceCharge = withdrawalsDetail.getDeductionAmount().subtract(amount);
        // ===========================================start保存可用账号收入明细记录==========================================
        AccountInfoDTO availableAccountInfo = iAccountInfoService.selectProfitAccount(callBack.getServiceProviderId(),
                callBack.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);

        BigDecimal balanceOfWithdrawalToAccount = availableAccountInfo.getBalance().add(amount);
        availableAccountInfo.setBalance(balanceOfWithdrawalToAccount);
        AccountInoutDetail availableAccountDetail = new AccountInoutDetail();
        availableAccountDetail.setId(snowflakeId());
        availableAccountDetail.setBusTradeNo(String.valueOf(withdrawalsDetail.getId()));
        availableAccountDetail.setBalance(availableAccountInfo.getBalance());
        availableAccountDetail.setAmount(amount);
        availableAccountDetail.setCurrency(availableAccountInfo.getCurrency());
        availableAccountDetail.setTradeType(TradeTypeEnum.WITHDRAW_IN_ACCOUNT.getTradeType());
        availableAccountDetail.setInOutType(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
        availableAccountDetail.setAccountId(availableAccountInfo.getId());
        availableAccountDetail.setAccountName(availableAccountInfo.getName());
        availableAccountDetail.setCreateTime(DateTimeUtil.getUTCDate());
        availableAccountDetail.setUpdateTime(DateTimeUtil.getUTCDate());
        boolean availableAccountWithdraw = accountInoutDetailServiceImpl.save(availableAccountDetail);
        if (availableAccountWithdraw) {
            log.info("业务订单号：{}，回调订单号：{} 账号id：{},收入-提现到账:{} ", callBack.getBusTradeNo(),
                    callBack.getOrderId(), availableAccountInfo.getId(), callBack.getPay());
        }

        BigDecimal withdrawalFeeBalance = availableAccountInfo.getBalance().add(serviceCharge);
        availableAccountInfo.setBalance(withdrawalFeeBalance);
        AccountInoutDetail withdrawalCommissionDetail = new AccountInoutDetail();
        withdrawalCommissionDetail.setId(snowflakeId());
        withdrawalCommissionDetail.setBusTradeNo(String.valueOf(withdrawalsDetail.getId()));
        withdrawalCommissionDetail.setBalance(availableAccountInfo.getBalance());
        withdrawalCommissionDetail.setAmount(serviceCharge);
        withdrawalCommissionDetail.setCurrency(availableAccountInfo.getCurrency());
        withdrawalCommissionDetail.setTradeType(TradeTypeEnum.SERVICE_CHARGE.getTradeType());
        withdrawalCommissionDetail.setInOutType(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
        withdrawalCommissionDetail.setAccountId(availableAccountInfo.getId());
        withdrawalCommissionDetail.setAccountName(availableAccountInfo.getName());
        withdrawalCommissionDetail.setCreateTime(DateTimeUtil.getUTCDate());
        withdrawalCommissionDetail.setUpdateTime(DateTimeUtil.getUTCDate());
        boolean serviceChargeWithdraw = accountInoutDetailServiceImpl.save(withdrawalCommissionDetail);
        if (serviceChargeWithdraw) {
            log.info("业务订单号：{}，回调订单号：{} 账号id：{},收入-提现手续费:{} ", callBack.getBusTradeNo(),
                    callBack.getOrderId(), availableAccountInfo.getId(), callBack.getPay());
        }
        // 新增可用账户余额
        int availableRes = iAccountInfoService.addBalance(availableAccountInfo, withdrawalsDetail.getDeductionAmount());
        if (availableRes > 0) {
            log.info("业务订单号：{}，可用账户id:{} 新增余额成功：{}", callBack.getBusTradeNo(), availableAccountInfo.getId(),
                    JSONObject.toJSONString(withdrawalsDetail.getDeductionAmount()));
        }
        // ===========================================end保存可用账号收入明细记录============================================


        // ===========================================start保存冻结账号收入明细记录==========================================
        // 保存两条冻结账号支出明细记录：一条是冻结手续费，一条是冻结提现金额（client_account_inout_detail）
        // 查询冻结账户信息
        AccountInfoDTO freezeAccountInfo = iAccountInfoService.selectProfitAccount(callBack.getServiceProviderId(),
                callBack.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_FREEZE);
        // 减去提现金额
        BigDecimal frozenAccountBalance = freezeAccountInfo.getBalance().subtract(amount);
        freezeAccountInfo.setBalance(frozenAccountBalance);
        AccountInoutDetail toTheAccountDetail = new AccountInoutDetail(freezeAccountInfo.getId(), freezeAccountInfo.getName(), String.valueOf(withdrawalsDetail.getId()),
                ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT, TradeTypeEnum.WITHDRAW_FAIL_UNFREEZING.getTradeType(), amount, frozenAccountBalance, freezeAccountInfo.getCurrency());
        boolean toTheAccountFlag = accountInoutDetailServiceImpl.save(toTheAccountDetail);
        if (toTheAccountFlag) {
            log.info("业务订单号：{}，回调订单号：{} 账号id：{},提现失败解冻金额:{} ", callBack.getBusTradeNo(),
                    callBack.getOrderId(), freezeAccountInfo.getId(), callBack.getPay());
        }

        // 减去手续费余额
        BigDecimal frozenAccountBalance2 = freezeAccountInfo.getBalance().subtract(serviceCharge);
        AccountInoutDetail serviceChargeDetail = getAccountInoutDetail(String.valueOf(withdrawalsDetail.getId()), frozenAccountBalance2, serviceCharge,
                freezeAccountInfo, TradeTypeEnum.WITHDRAWAL_FAILURE_FEE_UNFROZEN,
                ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT, freezeAccountInfo.getId());
        boolean serviceChargeFlag = accountInoutDetailServiceImpl.save(serviceChargeDetail);
        if (serviceChargeFlag) {
            log.info("业务订单号：{}，回调订单号：{} 账号：{},提现失败手续费解冻金额:{} ", callBack.getBusTradeNo(),
                    callBack.getOrderId(), freezeAccountInfo.getId(), serviceCharge.toString());
        }

        int freezeRes = iAccountInfoService.subBalance(freezeAccountInfo.getId(), withdrawalsDetail.getDeductionAmount());
        if (freezeRes > 0) {
            log.info("业务订单号：{}，冻结账户余额成功：{}", callBack.getBusTradeNo(),
                    JSONObject.toJSONString(withdrawalsDetail.getDeductionAmount()));
        }

        // ===========================================end保存冻结账号收入明细记录============================================

        updateWithdrawalsDetail.setWithdrawalsFailureReason(callBack.getStatusMessage());
        updateWithdrawalsDetail.setStatus(callBack.getSendNotify());
        // 更新账号生成退汇明细
        LambdaUpdateWrapper<WithdrawalsDetail> updateWrapper = Wrappers.lambdaUpdate(WithdrawalsDetail.class);
        updateWrapper.eq(WithdrawalsDetail::getBusTradeNo, callBack.getBusTradeNo());
        boolean result = withdrawalsDetailServiceImpl.update(updateWithdrawalsDetail, updateWrapper);
        if (result) {
            log.info("业务订单号：{},提现明细状态更新成功：{}", callBack.getBusTradeNo(), updateWithdrawalsDetail);
        } else {
            log.error("业务订单号：{}提现明细更新失败：{}", callBack.getBusTradeNo(), updateWithdrawalsDetail);
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
    }

    /**
     * 提现成功
     * <p>
     * 提现成功需要保存两条冻结账号支出明细记录：一条是解冻手续费，一条是解冻提现金额（client_account_inout_detail）
     * 同时需要保存可用账号的支出明细记录：一条是扣除手续费记录，一条时扣除提现金额记录
     * 最后更新提现明细表数据（client_withdrawals_detail）
     *
     * @param callBack
     */
    @Transactional(rollbackFor = Exception.class)
    public void withdrawalSuccessfulHandler(YzhCallBack callBack, WithdrawalsDetail updateWithdrawalsDetail, WithdrawalsDetail withdrawalsDetail) {
        log.info("========================业务订单号：{}提现成功处理====================================", callBack.getBusTradeNo());
        // 到账金额
        BigDecimal amount = new BigDecimal(callBack.getPay());
        // 手续费 = 扣除金额 - 到账金额
        BigDecimal serviceCharge = withdrawalsDetail.getDeductionAmount().subtract(amount);
        // ===========================================start保存冻结账号收入明细记录=============================================
        // 保存两条冻结账号支出明细记录：一条是解冻手续费，一条是解冻提现金额（client_account_inout_detail）
        // 查询冻结账户信息
        AccountInfoDTO freezeAccountInfo = iAccountInfoService.selectProfitAccount(callBack.getServiceProviderId(),
                callBack.getCurrency(),
                AccountTypeEnum.ACCOUNT_TYPE_FREEZE);
        BigDecimal balance1 = freezeAccountInfo.getBalance().subtract(amount);
        freezeAccountInfo.setBalance(balance1);

        AccountInoutDetail toTheAccountDetail = getAccountInoutDetail(String.valueOf(withdrawalsDetail.getId()), balance1, amount,
                freezeAccountInfo, TradeTypeEnum.WITHDRAW_SUCCEED_UNFREEZING,
                ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT, freezeAccountInfo.getId());
        boolean toTheAccountFlag = accountInoutDetailServiceImpl.save(toTheAccountDetail);
        if (toTheAccountFlag) {
            log.debug("业务订单号：{}，保存冻结账户==提现到账解冻==收支明细：{}", callBack.getBusTradeNo(), JSONObject.toJSONString(toTheAccountDetail));
            log.info("业务订单号：{}，冻结账户id：{},支出-提现到账解冻金额:{}", callBack.getBusTradeNo(), freezeAccountInfo.getId(), callBack.getPay());
        }

        BigDecimal balance2 = freezeAccountInfo.getBalance().subtract(serviceCharge);
        AccountInoutDetail serviceChargeDetail = getAccountInoutDetail(String.valueOf(withdrawalsDetail.getId()), balance2, serviceCharge,
                freezeAccountInfo, TradeTypeEnum.WITHDRAW_COMMISSION_SUCCEED_UNFREEZING,
                ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT, freezeAccountInfo.getId());

        boolean serviceChargeFlag = accountInoutDetailServiceImpl.save(serviceChargeDetail);
        if (serviceChargeFlag) {
            log.debug("业务订单号：{}，保存冻结账户==提现到账手续费解冻==收支明细：{}", callBack.getBusTradeNo(), JSONObject.toJSONString(serviceChargeDetail));
            log.info("业务订单号：{}，冻结账户id：{},提现到账手续费解冻金额:{}", callBack.getBusTradeNo(), freezeAccountInfo.getId(), serviceCharge.toString());
        }

        // 扣除冻结账户余额
        AccountInfoDTO freezeAccount = iAccountInfoService.selectProfitAccount(callBack.getServiceProviderId(),
                callBack.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_FREEZE);
        int freezeRes = iAccountInfoService.subBalance(freezeAccount.getId(), withdrawalsDetail.getDeductionAmount());
        if (freezeRes > 0) {
            log.info("业务订单号：{}，冻结账户:{}==扣除==冻结余额：{}", callBack.getBusTradeNo(), freezeAccount.getId(),
                    withdrawalsDetail.getDeductionAmount().toString());
        }
        // ===========================================end保存冻结账号收入明细记录=============================================


        // ===========================================start保存平台账户收入明细===========================================
        // 查询可用账户信息
        AccountInfoDTO platformAccountInfo = iAccountInfoService.selectProfitAccount(1L, callBack.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);

        // 支出-提现手续费
        AccountInoutDetail platformDetail = getAccountInoutDetail(String.valueOf(withdrawalsDetail.getId()), platformAccountInfo.getBalance().add(serviceCharge),
                serviceCharge, platformAccountInfo, TradeTypeEnum.SERVICE_CHARGE,
                ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN, platformAccountInfo.getId());
        boolean platformCommissionDetails = accountInoutDetailServiceImpl.save(platformDetail);
        if (platformCommissionDetails) {
            log.info("业务订单号：{}，保存平台账户==提现手续费==收支明细：{}", callBack.getBusTradeNo(), JSONObject.toJSONString(platformDetail));
        }

        int platformRes = iAccountInfoService.addBalance(platformAccountInfo, serviceCharge);

        if (platformRes > 0) {
            log.info("业务订单号：{}，平台可用账户id：{},收入-提现手续费金额:{}", callBack.getBusTradeNo(), platformAccountInfo.getId(), serviceCharge.toString());
        }
        // ===========================================end保存平台账户收入明细=============================================

        // 查询回单地址
        YunZhangHuEleReceiptFileDTO receiptFileDTO = new YunZhangHuEleReceiptFileDTO();
        receiptFileDTO.setRef(callBack.getRef());
        receiptFileDTO.setOrderId(callBack.getOrderId());
        receiptFileDTO.setBusTradeNo(callBack.getBusTradeNo());
        YunZhangHuReceiptFileResponse eleReceiptFile = yunZhangHuwithdrawImpl.getEleReceiptFile(receiptFileDTO);

        if (!Objects.isNull(eleReceiptFile)) {
            // 提现成功回单
            updateWithdrawalsDetail.setWithdrawalsSuccessReceiptUrl(eleReceiptFile.getUrl());
        } else {
            // 提现回单
            updateWithdrawalsDetail.setWithdrawalsSuccessReceiptUrl("");
        }
        updateWithdrawalsDetail.setStatus(callBack.getSendNotify());
        // 提现明细表更新记录client_withdrawals_detail
        LambdaUpdateWrapper<WithdrawalsDetail> updateWrapper = Wrappers.lambdaUpdate(WithdrawalsDetail.class);
        updateWrapper.eq(WithdrawalsDetail::getBusTradeNo, callBack.getBusTradeNo());
        boolean result = withdrawalsDetailServiceImpl.update(updateWithdrawalsDetail, updateWrapper);
        if (result) {
            log.info("业务订单号：{},提现明细状态更新成功：{}", callBack.getBusTradeNo(), updateWithdrawalsDetail);
        } else {
            log.error("业务订单号：{}提现明细更新失败：{}", callBack.getBusTradeNo(), updateWithdrawalsDetail);
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
    }

    /**
     * 退汇处理
     *
     * @param callBack
     */
    @Transactional(rollbackFor = Exception.class)
    public void returnRemittanceHandler(YzhCallBack callBack, WithdrawalsDetail updateWithdrawalsDetail, WithdrawalsDetail withdrawalsDetail) {
        log.info("========================业务订单号：{}退汇处理====================================", callBack.getBusTradeNo());
        // 到账金额
        BigDecimal amount = new BigDecimal(callBack.getPay());

        //  退回正常提现金额并且退回手续费
        // ===========================================start保存可用账户收入明细=============================================


        // 查询可用账户信息
        AccountInfoDTO availableAccountInfo = iAccountInfoService.selectProfitAccount(callBack.getServiceProviderId(),
                callBack.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);

        // 收入-退汇
        BigDecimal balance = availableAccountInfo.getBalance().add(amount);
        availableAccountInfo.setBalance(balance);
        AccountInoutDetail availableCashDetail = getAccountInoutDetail(String.valueOf(withdrawalsDetail.getId()), availableAccountInfo.getBalance(), amount,
                availableAccountInfo, TradeTypeEnum.RETURN_REMITTANCE,
                ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN, availableAccountInfo.getId());
        boolean withdrawalDetails = accountInoutDetailServiceImpl.save(availableCashDetail);
        if (withdrawalDetails) {
            log.info("业务订单号：{}，可用账户id:{},收入-退汇-金额：{}", callBack.getBusTradeNo(), availableAccountInfo.getId(), amount.toString());
        }
        // 收入-手续费
        BigDecimal serviceCharge = withdrawalsDetail.getServiceCharge();
        BigDecimal reexchangeBalance = availableAccountInfo.getBalance().add(serviceCharge);
        availableAccountInfo.setBalance(reexchangeBalance);
        AccountInoutDetail availableCommission = getAccountInoutDetail(String.valueOf(withdrawalsDetail.getId()), availableAccountInfo.getBalance(),
                serviceCharge, availableAccountInfo, TradeTypeEnum.SERVICE_CHARGE,
                ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN, availableAccountInfo.getId());
        boolean availableCommissionDetails = accountInoutDetailServiceImpl.save(availableCommission);
        if (availableCommissionDetails) {
            log.info("业务订单号：{}，可用账户id:{},收入-手续费-金额：{}", callBack.getBusTradeNo(), availableAccountInfo.getId(), withdrawalsDetail.getServiceCharge().toString());
        }

        AccountInfoDTO accountInfoDTO = new AccountInfoDTO();
        BeanUtils.copyProperties(availableAccountInfo, accountInfoDTO);
        // 新增可用账户余额
        int freezeRes = iAccountInfoService.addBalance(accountInfoDTO, withdrawalsDetail.getDeductionAmount());
        if (freezeRes > 0) {
            log.info("业务订单号：{}，可用账户id:{}==新增==可用余额：{}", callBack.getBusTradeNo(), availableAccountInfo.getId(), withdrawalsDetail.getDeductionAmount().toString());
        }

        // ===========================================end保存可用账户收入明细=============================================

        // ===========================================start保存平台账户收入明细===========================================
        // 查询可用账户信息
        AccountInfoDTO platformAccountInfo = iAccountInfoService.selectProfitAccount(1L, callBack.getCurrency(),
                AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);

        // 支出-提现手续费
        AccountInoutDetail platformDetail = getAccountInoutDetail(String.valueOf(withdrawalsDetail.getId()), platformAccountInfo.getBalance(),
                withdrawalsDetail.getServiceCharge(), platformAccountInfo, TradeTypeEnum.WITHDRAW_COMMISSION,
                ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT, platformAccountInfo.getId());
        boolean platformCommissionDetails = accountInoutDetailServiceImpl.save(platformDetail);

        if (platformCommissionDetails) {
            log.debug("业务订单号：{}，保存平台可用账户==提现手续费==收支明细：{}", callBack.getBusTradeNo(), JSONObject.toJSONString(platformDetail));
            log.info("业务订单号：{}，平台可用账户id：{},支出-提现手续费金额:{}", callBack.getBusTradeNo(), platformAccountInfo.getId(), withdrawalsDetail.getServiceCharge().toString());
        }
        int platformRes = iAccountInfoService.subBalance(platformAccountInfo.getId(), withdrawalsDetail.getServiceCharge());
        if (platformRes > 0) {
            log.info("业务订单号：{}，平台可用账户:{}==扣除==可用余额：{}", callBack.getBusTradeNo(), platformAccountInfo.getId(), withdrawalsDetail.getServiceCharge().toString());
        }
        // ===========================================end保存平台账户收入明细=============================================


        updateWithdrawalsDetail.setReturnRemittanceReason(callBack.getStatusDetailMessage());

        String finishedTime = callBack.getFinishedTime();
        // 解析回调时间为 Date 对象
        DateTime localTime = DateUtil.parse(finishedTime, "yyyy-MM-dd HH:mm:ss");
        // 将 localTime 转换为 UTC 时间
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String utcTime = dateFormat.format(localTime);
        DateTime returnRemittanceTime = DateUtil.parse(utcTime);

        updateWithdrawalsDetail.setReturnRemittanceTime(returnRemittanceTime);
        updateWithdrawalsDetail.setStatus(callBack.getSendNotify());
        // 更新账号生成退汇明细
        LambdaUpdateWrapper<WithdrawalsDetail> updateWrapper = Wrappers.lambdaUpdate(WithdrawalsDetail.class);
        updateWrapper.eq(WithdrawalsDetail::getBusTradeNo, callBack.getBusTradeNo());
        boolean result = withdrawalsDetailServiceImpl.update(updateWithdrawalsDetail, updateWrapper);
        if (result) {
            log.info("业务订单号：{},提现明细状态更新成功：{}", callBack.getBusTradeNo(), updateWithdrawalsDetail);
        } else {
            log.error("业务订单号：{}提现明细更新失败：{}", callBack.getBusTradeNo(), updateWithdrawalsDetail);
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
    }

    @NotNull
    private AccountInoutDetail getAccountInoutDetail(String busTradeNo, BigDecimal balance, BigDecimal amount,
                                                     AccountInfoDTO freezeAccountInfo, TradeTypeEnum tradeTypeEnum,
                                                     int accountInoutTypeOut, Long accountId) {
        AccountInoutDetail toTheAccountDetail = new AccountInoutDetail();
        toTheAccountDetail.setId(snowflakeId());
        toTheAccountDetail.setBusTradeNo(busTradeNo);
        toTheAccountDetail.setBalance(balance);
        toTheAccountDetail.setAmount(amount);
        toTheAccountDetail.setCurrency(freezeAccountInfo.getCurrency());
        toTheAccountDetail.setTradeType(tradeTypeEnum.getTradeType());
        toTheAccountDetail.setInOutType(accountInoutTypeOut);
        toTheAccountDetail.setAccountId(accountId);
        toTheAccountDetail.setAccountName(freezeAccountInfo.getName());
        toTheAccountDetail.setCreateTime(DateTimeUtil.getUTCDate());
        toTheAccountDetail.setUpdateTime(DateTimeUtil.getUTCDate());
        return toTheAccountDetail;
    }
    @Override
    public GetOrderResponse getOrderInfoByOrderId(String busTradeNo) {
        WithdrawalsDetail withdrawalsDetail = withdrawalsDetailMapper.selectBybusTradeNo(busTradeNo);
        if (Objects.isNull(withdrawalsDetail) || StringUtil.isEmpty(withdrawalsDetail.getWithdrawalsOrderId())) {
            log.error("未找到订单或订单异常 业务单号：{} 订单号:{}", busTradeNo, withdrawalsDetail.getWithdrawalsOrderId());
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        YunZhangHuGetOrderDTO getOrderInfo = new YunZhangHuGetOrderDTO();
        getOrderInfo.setBusTradeNo(busTradeNo);
        if (WithdrawalChannelTypeEnum.BANK_CARD.getType().equals(withdrawalsDetail.getReceivingAccountType())) {
            getOrderInfo.setChannel(WithdrawalChannelTypeEnum.BANK_CARD.getDesc());
        }
        if (WithdrawalChannelTypeEnum.ALIPAY.getType().equals(withdrawalsDetail.getReceivingAccountType())) {
            getOrderInfo.setChannel(WithdrawalChannelTypeEnum.ALIPAY.getDesc());
        }
        return yunZhangHuwithdrawImpl.getOrderInfo(getOrderInfo,withdrawalsDetail);
    }

    @Override
    public void updateOrderInfo(String busTradeNo) {
        // 查询云账户接口
        GetOrderResponse orderInfo = getOrderInfoByOrderId(busTradeNo);
        if (!Objects.isNull(orderInfo)) {
            log.info("云账户查询信息：{}", JSONObject.toJSONString(orderInfo));
            YzhCallBack callback = orderInfoCallbackConvert(orderInfo, busTradeNo);
            YunZhangHuWithdrawalCorrectionImpl bean = ApplicationContextUtils.getBean(YunZhangHuWithdrawalCorrectionImpl.class);
            // 触发回调
            bean.callbackNotification(callback);
        }
    }


    /**
     * 订单数据转回调数据
     *
     * @param orderInfo
     * @param busTradeNo
     * @return
     */
    private YzhCallBack orderInfoCallbackConvert(GetOrderResponse orderInfo,String busTradeNo) {
        YzhCallBack yzhCallBack = new YzhCallBack();
        yzhCallBack.setOrderId(orderInfo.getOrderId());
        yzhCallBack.setBusTradeNo(busTradeNo);
        yzhCallBack.setStatusDetail(orderInfo.getStatusDetail());
        yzhCallBack.setStatusMessage(orderInfo.getStatusMessage());
        yzhCallBack.setStatusDetailMessage(orderInfo.getStatusDetailMessage());
        yzhCallBack.setFinishedTime(orderInfo.getFinishedTime());
        yzhCallBack.setPay(orderInfo.getPay());
        yzhCallBack.setRef(orderInfo.getRef());
        yzhCallBack.setStatus(orderInfo.getStatus());
        if (YzhStatus.HAVE_PAID_1.equals(orderInfo.getStatus())) {
            // 支付成功
            yzhCallBack.setSendNotify(WithdrawalOrderStatus.SUCCESSFUL_WITHDRAWAL);
        } else if (YzhStatus.PAY_FAIL_2.equals(orderInfo.getStatus()) || YzhStatus.CANCEL_PAYMENT_15.equals(orderInfo.getStatus())) {
            // 失败
            yzhCallBack.setSendNotify(WithdrawalOrderStatus.WITHDRAWAL_FAILURE);
        } else if (YzhStatus.PAY_FAIL_9.equals(orderInfo.getStatus())) {
            // 退汇
            yzhCallBack.setSendNotify(WithdrawalOrderStatus.REEXCHANGE);
        } else if (YzhStatus.HANG_UP_4.equals(orderInfo.getStatus())){
            log.info("订单挂起不做处理：{}", JSON.toJSONString(orderInfo));
        }else {
            log.error("订单信息转换异常：{}", JSON.toJSONString(orderInfo));
            throw new BaseException(SourceErrorType.SERVICE);
        }
        return yzhCallBack;
    }
}
