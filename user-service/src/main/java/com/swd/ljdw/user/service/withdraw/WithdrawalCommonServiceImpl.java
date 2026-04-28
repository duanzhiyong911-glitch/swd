package com.swd.ljdw.user.service.withdraw;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.*;
import com.swd.ljdw.user.entity.pojo.YzhCallBack;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuWithdrawResponseVO;
import com.swd.ljdw.user.enums.AccountTypeEnum;
import com.swd.ljdw.user.enums.TradeTypeEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.ServiceProviderMapper;
import com.swd.ljdw.user.mapper.core.WithdrawalsDetailMapper;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.RedissonUtils;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author ch
 * @since 2023年7月31日
 * 平台提现公共接口实现
 */
@Slf4j
@Service
public class WithdrawalCommonServiceImpl implements WithdrawalCommonService {

    @Value("${yzh.enableSmsVerify}")
    private Boolean enableSmsVerify;
    @Autowired
    private RedissonUtils redissonUtils;
    @Autowired
    private RedisService redisService;
    @Autowired
    private IAccountInfoService iAccountInfoService;
    @Autowired
    protected WithdrawalsDetailMapper withdrawalsDetailMapper;
    @Autowired
    @Lazy
    private IWithdrawalsDetailService withdrawalsDetailServiceImpl;
    @Autowired
    private IAccountInoutDetailService accountInoutDetailServiceImpl;
    @Autowired
    private ServiceProviderMapper serviceProviderMapper;

    @Autowired
    private IRealNameAuthService realNameAuthService;

    @Override
    public void captchaCheck(String uuid, String phone, String verificationCode) {
        if (enableSmsVerify) {
            //校验手机短信验证码
            String cacheVerificationCode = redisService.get(RedisConstant.getSmsUuidKey(uuid, phone));
            if (StringUtil.isBlank(cacheVerificationCode) || !cacheVerificationCode.equals(verificationCode)) {
                throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
            }
        }
    }

    /**
     * 雪花算法
     *
     * @return the string
     */
    public Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }

    /**
     * 计算提现金额
     *
     * @param withDetDTO
     */
    public void calculateTheWithdrawalAmount(WithdrawalsDetailDTO withDetDTO) {
        log.info("计算前===》提现金额：{}，到账金额：{}，手续费：{}，扣除金额：{}", withDetDTO.getWithdrawalsAmount(),
                withDetDTO.getReceivedAmount(), withDetDTO.getServiceCharge(), withDetDTO.getDeductionAmount());
        // 查询可用账户信息
        AccountInfoDTO availableAccountInfo = iAccountInfoService.selectProfitAccount(withDetDTO.getServiceProviderId(),
                withDetDTO.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
        // 设置账户id，后面保存提现明细要用
        withDetDTO.setAvailableAccountId(availableAccountInfo.getId());
        // 可用余额小于或等于0
        if (availableAccountInfo.getBalance().intValue() <= 0) {
            log.warn("可用余额不足：{},提现失败！", availableAccountInfo.getBalance().toString());
            throw new BaseException(DetailedErrorType.INSUFFICIENT_BALANCE);
        }
        /**
         * 个人提现： 如果扣除金额<=可用余额，则提现金额=到账金额，扣除金额=提现金额+手续费（手续费=提现金额*提现费率），
         *          为整数时只显示整数，只有一位小数时只显示一位小数，两位小数及以上时精度精确到小数点后两位（向上保留两位小数）。
         *          手续费向上保留两位小数，到账金额向下保留两位小数；
         *
         *          如果扣除金额>可用余额，则扣除金额=提现金额，到账金额=扣除金额-手续费（手续费=提现金额*提现费率）
         */
        if (withDetDTO.getType().equals(WithdrawalTypeEnum.PERSONAL_WITHDRAWAL.getType())) {
            // 提现金额(到账金额向下保留两位小数)
            BigDecimal withdrawalsAmount = withDetDTO.getWithdrawalsAmount().setScale(2, RoundingMode.DOWN);
            // 费率
            BigDecimal rate = WithdrawalChargeRateEnum.PERSONAL_CHARGE_RATE.getRate();
            // 手续费(两位小数及以上时精度精确到小数点后两位（向上保留两位小数）)
            BigDecimal serviceCharge = withdrawalsAmount.multiply(rate).setScale(2, RoundingMode.UP);
            // 扣除金额
            BigDecimal deductionAmount = withdrawalsAmount.add(serviceCharge);

            // 扣除金额<=可用余额，则提现金额=到账金额，扣除金额=到账金额+手续费（手续费=提现金额*提现费率）
            if (availableAccountInfo.getBalance().compareTo(deductionAmount) >= 0) {
                // 到账金额
                BigDecimal receivedAmount = withdrawalsAmount;
                // 校验到账金额
                checkAmount(receivedAmount, withDetDTO.getReceivedAmount(), "校验到账金额");
                // 校验手续费
                checkAmount(serviceCharge, withDetDTO.getServiceCharge(), "校验手续费");
                // 校验扣除金额
                checkAmount(deductionAmount, withDetDTO.getDeductionAmount(), "校验扣除金额");
            } else {
                // 手续费
                serviceCharge = withdrawalsAmount.multiply(rate).setScale(2, RoundingMode.UP);
                // 到账金额
                BigDecimal receivedAmount = withdrawalsAmount.subtract(serviceCharge);
                // 校验到账金额
                checkAmount(receivedAmount, withDetDTO.getReceivedAmount(), "校验到账金额");
                // 校验手续费
                checkAmount(serviceCharge, withDetDTO.getServiceCharge(), "校验手续费");
                // 校验扣除金额
                checkAmount(withdrawalsAmount, withDetDTO.getDeductionAmount(), "校验扣除金额");
            }
        }
        log.info("计算后===》提现金额：{}，到账金额：{}，手续费：{}，扣除金额：{}", withDetDTO.getWithdrawalsAmount(),
                withDetDTO.getReceivedAmount(), withDetDTO.getServiceCharge(), withDetDTO.getDeductionAmount());

        /**
         * 企业提现：校验扣除金额，如果扣除金额>可用金额，则提示“扣除金额超出可用余额”；
         * 费率固定为1%（10/20修改）
         * 扣除金额计算公式修改：
         * 扣除金额 = 提现金额 + {提现金额 / (1+税率) * (6%-税率) * (1+12%)} + 提现金额 * 1%（10/20修改）
         */
        if (withDetDTO.getType().equals(WithdrawalTypeEnum.ENTERPRISE_WITHDRAWAL.getType())) {
            // 企业费率 1%
            BigDecimal chargeRate = WithdrawalChargeRateEnum.ENTERPRISE_CHARGE_RATE.getRate();
            // 企业税率 小于等于6% 前端传6 转成0.06
            BigDecimal taxRate = withDetDTO.getTaxRate().divide(BigDecimal.valueOf(100), 4, RoundingMode.DOWN);
            if (availableAccountInfo.getBalance().compareTo(withDetDTO.getDeductionAmount()) < 0) {
                throw new BaseException(DetailedErrorType.INSUFFICIENT_BALANCE);
            } else {
                // 提现金额
                BigDecimal withdrawalsAmount = withDetDTO.getWithdrawalsAmount();
                // 到账金额(到账金额向下保留两位小数)
                BigDecimal receivedAmount = withdrawalsAmount.setScale(2, RoundingMode.DOWN);
                // 手续费(两位小数及以上时精度精确到小数点后两位（向上保留两位小数）)
                BigDecimal serviceCharge = withdrawalsAmount.multiply(chargeRate).setScale(2, RoundingMode.UP);
                /**
                 * 扣除金额 = 提现金额 (withdrawalsAmount)
                 *           + 提现金额 * 1% (serviceCharge)
                 *           + {提现金额 / (1+税率) * (6%-税率) * (1+12%)} (taxDiff)
                  */
                BigDecimal taxDiff = BigDecimal.ZERO;
                if (taxRate.compareTo(BigDecimal.valueOf(0.06)) != 0){
                    BigDecimal variable1 = BigDecimal.ONE.add(taxRate);
                    BigDecimal variable2 = BigDecimal.valueOf(0.06).subtract(taxRate);
                    BigDecimal variable3 = withdrawalsAmount.divide(variable1, 6, RoundingMode.UP);
                    BigDecimal variable4 = variable3.multiply(variable2);
                    BigDecimal variable5 = variable4.multiply(BigDecimal.valueOf(1.12));
                    log.info("企业提现-补差额(税)计算：" + "提现金额 / (1+税率) * (6%-税率) * (1+12%) =" +
                            withdrawalsAmount + "/" + variable1 + "*" + variable2 + "*" + BigDecimal.valueOf(1.12) + "=" +
                            variable3 + "*" + variable4 + "=" + variable5);
                    taxDiff = variable5.setScale(2, RoundingMode.UP);
                }
                BigDecimal deductionAmount = withdrawalsAmount.add(serviceCharge).add(taxDiff);
                // 入参设置补差额
                withDetDTO.setTaxDiff(taxDiff);
                log.info("企业提现扣除金额 = 提现金额 + 手续费 + 补差额(税) = "
                        + withdrawalsAmount + "+" + serviceCharge + "+" + taxDiff + "=" + deductionAmount);

                // 校验到账金额
                checkAmount(receivedAmount, withDetDTO.getReceivedAmount(), "校验到账金额");
                // 校验手续费
                checkAmount(serviceCharge, withDetDTO.getServiceCharge(), "校验手续费");
                // 校验扣除金额
                checkAmount(deductionAmount, withDetDTO.getDeductionAmount(), "校验扣除金额");
            }
        }
    }

    private void checkAmount(BigDecimal calculatedAmount, BigDecimal incomingAmount, String logStr) {
        if (incomingAmount.compareTo(calculatedAmount) != 0) {
            log.error("{}错误，前端入参：{}，后端计算金额：{}", logStr, incomingAmount.toString(), calculatedAmount.toString());
            throw new BaseException(DetailedErrorType.INSUFFICIENT_BALANCE);
        }
    }


    /**
     * 校验账户和限额
     * 每笔最少提现100元，每日和每月提现限额9.8万元
     *
     * @param withDetDTO
     */
    public void amountLimitCheck(WithdrawalsDetailDTO withDetDTO) {
        BigDecimal withdrawalsAmount = withDetDTO.getWithdrawalsAmount();
        // 校验每笔最少提现100元，每日和每月提现限额9.8万元
        if (withdrawalsAmount.compareTo(new BigDecimal("100")) < 0) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        // 获取当前日期
        DateTime currentDate = DateUtil.date();
        // 获取当前月份的第一天
        DateTime firstDayOfMonth = DateUtil.beginOfMonth(currentDate);
        // 获取当天的结束时间
        DateTime todayEnd = DateUtil.endOfDay(currentDate);
        // 格式化为字符串
        String firstDayStr = DateUtil.format(firstDayOfMonth, "yyyy-MM-dd HH:mm:ss");
        String currentDateStr = DateUtil.format(todayEnd, "yyyy-MM-dd HH:mm:ss");
        // 查询总金额
        BigDecimal withdrawalsTotalAmount = withdrawalsDetailMapper.getWithdrawalsTotalAmountByDate(withDetDTO.getAvailableAccountId(), firstDayStr, currentDateStr);
        log.info("账户：{}，{}~{} 提现总额为：{}", withDetDTO.getAvailableAccountId(), firstDayStr, currentDateStr, withdrawalsTotalAmount);
        BigDecimal maxLimit = new BigDecimal("98000");
        if (!Objects.isNull(withdrawalsTotalAmount) && maxLimit.compareTo(withdrawalsTotalAmount.add(withDetDTO.getWithdrawalsAmount())) <= 0) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
    }

    /**
     * 提现记录保存
     *
     * @param withDetDTO
     * @param busTradeNo
     */
    @Transactional(rollbackFor = Exception.class)
    public void recordDataPersistence(WithdrawalsDetailDTO withDetDTO, String busTradeNo) {

        // 查询服务商信息
        ServiceProviderDTO serviceProviderDTO = serviceProviderMapper.selectById(withDetDTO.getServiceProviderId());
        if (Objects.isNull(serviceProviderDTO)) {
            log.error("账户异常");
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        // 生成提现明细
        WithdrawalsDetail insertWithDetail = getWithdrawalsDetail(withDetDTO, busTradeNo, serviceProviderDTO);
        boolean saveFlag = withdrawalsDetailServiceImpl.save(insertWithDetail);
        if (saveFlag) {
            log.info("业务订单号：{}，提现明细记录保存成功：{}", busTradeNo, JSONObject.toJSONString(insertWithDetail));
        }

        // ===========================================start保存可用账号支出明细记录=============================================
        // 是否是企业提现
        boolean isEnterprise = WithdrawalTypeEnum.ENTERPRISE_WITHDRAWAL.getType().equals(withDetDTO.getType());
        // 保存可用账号的支出明细记录：一条是扣除手续费记录，一条时扣除提现金额记录。如果是企业提现，还有一条补差额记录
        // 查询可用账户信息
        AccountInfoDTO availableAccountInfo = iAccountInfoService.selectProfitAccount(withDetDTO.getServiceProviderId(),
                withDetDTO.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);

        BigDecimal serviceCharge = withDetDTO.getServiceCharge();
        // 支出-提现明细
        // 可用账户在提现的时候会扣除；提现金额+手续费。例如账户可用金额109.8，提现100元，手续费9.8元，此时账户余额剩余0元。
        // 生成支出-提现明细的记录
        BigDecimal availableAccountBalance = availableAccountInfo.getBalance().subtract(withDetDTO.getReceivedAmount());
        availableAccountInfo.setBalance(availableAccountBalance);

        AccountInoutDetail availableCashDetail = new AccountInoutDetail(availableAccountInfo.getId(), availableAccountInfo.getName(),
                String.valueOf(insertWithDetail.getId()), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT, TradeTypeEnum.WITHDRAW.getTradeType(),
                withDetDTO.getReceivedAmount(), availableAccountBalance, withDetDTO.getCurrency());
        boolean withdrawalDetails = accountInoutDetailServiceImpl.save(availableCashDetail);

        if (withdrawalDetails) {
            log.debug("业务订单号：{}，保存可用账户==提现==收支明细：{}", busTradeNo, JSONObject.toJSONString(availableCashDetail));
            log.info("业务订单号：{}，可用账户id：{},支出-提现金额:{} ", busTradeNo, availableAccountInfo.getId(), withDetDTO.getReceivedAmount());
        }

        // 扣除手续费
        BigDecimal availableAccountBalance2 = availableAccountInfo.getBalance().subtract(serviceCharge);
        // 支出-提现手续费
        AccountInoutDetail availableCommission = new AccountInoutDetail(availableAccountInfo.getId(), availableAccountInfo.getName(),
                String.valueOf(insertWithDetail.getId()), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT, TradeTypeEnum.WITHDRAW_COMMISSION.getTradeType(),
                withDetDTO.getServiceCharge(), availableAccountBalance2, withDetDTO.getCurrency());
        boolean availableCommissionDetails = accountInoutDetailServiceImpl.save(availableCommission);
        if (availableCommissionDetails) {
            log.debug("业务订单号：{}，保存可用账户==提现手续费==收支明细：{}", busTradeNo, JSONObject.toJSONString(availableCommission));
            log.info("业务订单号：{}，可用账户id：{},支出-提现手续费金额:{}", busTradeNo, availableAccountInfo.getId(), serviceCharge.toString());
        }

        // 如果是企业提现，可用账户还需要记录补差额的支出
        if(isEnterprise){
            // 补差额
            BigDecimal taxDiff = withDetDTO.getTaxDiff();
            // 余额
            BigDecimal availableAccountBalance3 = availableAccountBalance2.subtract(taxDiff);
            // 支出-补差额
            AccountInoutDetail outTaxDiff = new AccountInoutDetail(availableAccountInfo.getId(), availableAccountInfo.getName(),
                    String.valueOf(insertWithDetail.getId()), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT, TradeTypeEnum.OUT_TAX_DIFF.getTradeType(),
                    taxDiff, availableAccountBalance3, withDetDTO.getCurrency());
            boolean taxDiffDetails = accountInoutDetailServiceImpl.save(outTaxDiff);
            if (taxDiffDetails) {
                log.debug("业务订单号：{}，保存可用账户==补差额==收支明细：{}", busTradeNo, JSONObject.toJSONString(outTaxDiff));
                log.info("业务订单号：{}，可用账户id：{},支出-补差额金额:{}", busTradeNo, availableAccountInfo.getId(), taxDiff.toString());
            }
        }

        // 扣除可用账户余额
        int availableRes = iAccountInfoService.subBalance(withDetDTO.getAvailableAccountId(), withDetDTO.getDeductionAmount());
        if (availableRes > 0) {
            log.info("业务订单号：{}，可用账户id:{}==扣除===可用账户余额成功：{}", busTradeNo, withDetDTO.getAvailableAccountId(),
                    JSONObject.toJSONString(withDetDTO.getDeductionAmount()));
        }
        // ===========================================end保存可用账号支出明细记录=============================================


        // ===========================================start保存冻结账号收入明细记录=============================================
        // 查询冻结账户信息
        AccountInfoDTO frozenAccountInfo = iAccountInfoService.selectProfitAccount(withDetDTO.getServiceProviderId(),
                withDetDTO.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_FREEZE);
        // 提现冻结记录
        AccountInoutDetail freezeDetail = new AccountInoutDetail();
        freezeDetail.setBusTradeNo(String.valueOf(insertWithDetail.getId()));
        freezeDetail.setCurrency(withDetDTO.getCurrency());
        freezeDetail.setAmount(withDetDTO.getReceivedAmount());
        freezeDetail.setTradeType(TradeTypeEnum.WITHDRAW_FREEZE.getTradeType());
        freezeDetail.setInOutType(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
        freezeDetail.setAccountName(frozenAccountInfo.getName());
        freezeDetail.setAccountId(frozenAccountInfo.getId());
        freezeDetail.setCreateTime(DateTimeUtil.getUTCDate());
        freezeDetail.setUpdateTime(DateTimeUtil.getUTCDate());
        // 余额
        BigDecimal balance = frozenAccountInfo.getBalance().add(withDetDTO.getReceivedAmount());
        frozenAccountInfo.setBalance(balance);
        freezeDetail.setBalance(balance);
        boolean insert = accountInoutDetailServiceImpl.save(freezeDetail);
        if (insert) {
            log.info("业务订单号：{}，保存冻结账户：{}==收入==提现冻结===收支明细：{}", busTradeNo,
                    frozenAccountInfo.getId(), JSONObject.toJSONString(freezeDetail));
        }
        // 手续费冻结记录
        AccountInoutDetail detailsOfWithdrawalFees = new AccountInoutDetail();
        detailsOfWithdrawalFees.setBusTradeNo(String.valueOf(insertWithDetail.getId()));
        detailsOfWithdrawalFees.setCurrency(withDetDTO.getCurrency());
        detailsOfWithdrawalFees.setAmount(withDetDTO.getServiceCharge());
        detailsOfWithdrawalFees.setTradeType(TradeTypeEnum.WITHDRAW_COMMISSION_FREEZE.getTradeType());
        detailsOfWithdrawalFees.setInOutType(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
        detailsOfWithdrawalFees.setAccountName(frozenAccountInfo.getName());
        detailsOfWithdrawalFees.setAccountId(frozenAccountInfo.getId());
        detailsOfWithdrawalFees.setCreateTime(DateTimeUtil.getUTCDate());
        detailsOfWithdrawalFees.setUpdateTime(DateTimeUtil.getUTCDate());
        // 余额
        BigDecimal balance2 = frozenAccountInfo.getBalance().add(withDetDTO.getServiceCharge());
        detailsOfWithdrawalFees.setBalance(balance2);
        boolean serviceChargeInsertRes = accountInoutDetailServiceImpl.save(detailsOfWithdrawalFees);
        if (serviceChargeInsertRes) {
            log.info("业务订单号：{}，保存冻结账户：{}==收入==提现手续费冻结===收支明细：{}", busTradeNo,
                    frozenAccountInfo.getId(), JSONObject.toJSONString(detailsOfWithdrawalFees));
        }

        // 如果是企业提现，冻结账户还需要记录补差额的收入
        if(isEnterprise){
            // 补差额
            BigDecimal taxDiff = withDetDTO.getTaxDiff();
            // 余额
            BigDecimal balance3 = balance2.add(taxDiff);
            AccountInoutDetail detailTaxDiff = new AccountInoutDetail();
            detailTaxDiff.setBusTradeNo(String.valueOf(insertWithDetail.getId()));
            detailTaxDiff.setCurrency(withDetDTO.getCurrency());
            detailTaxDiff.setBalance(balance3);
            detailTaxDiff.setAmount(taxDiff);
            // 收入-冻结补差额
            detailTaxDiff.setTradeType(TradeTypeEnum.IN_TAX_DIFF_FREEZE.getTradeType());
            detailTaxDiff.setInOutType(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
            detailTaxDiff.setAccountName(frozenAccountInfo.getName());
            detailTaxDiff.setAccountId(frozenAccountInfo.getId());
            detailTaxDiff.setCreateTime(DateTimeUtil.getUTCDate());
            detailTaxDiff.setUpdateTime(DateTimeUtil.getUTCDate());
            boolean success = accountInoutDetailServiceImpl.save(detailTaxDiff);
            if (success) {
                log.info("业务订单号：{}，保存冻结账户：{}==收入==补差额===收支明细：{}", busTradeNo,
                        frozenAccountInfo.getId(), JSONObject.toJSONString(detailTaxDiff));
            }
        }

        // 增加冻结账户余额
        AccountInfoDTO freezeAccount = iAccountInfoService.selectProfitAccount(withDetDTO.getServiceProviderId(),
                withDetDTO.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_FREEZE);
        int freezeRes = iAccountInfoService.addBalance(freezeAccount, withDetDTO.getDeductionAmount());
        if (freezeRes > 0) {
            log.info("业务订单号：{}，可用账户id：{}==新增===冻结账户余额成功：{}", busTradeNo, freezeAccount.getId(),
                    JSONObject.toJSONString(withDetDTO.getDeductionAmount()));
        }
        // ===========================================end保存冻结账号收入明细记录=============================================


    }

    public void yzhResponseFailHandle(WithdrawalsDetailDTO withDetDTO, String busTradeNo, String statusMessage) {
        // 失败处理
        YunZhangHuWithdrawalCorrectionImpl withdrawalCorrectionImpl = ApplicationContextUtils.getBean(YunZhangHuWithdrawalCorrectionImpl.class);
        YzhCallBack callBack = new YzhCallBack();
        callBack.setSendNotify(WithdrawalStatusEnum.WITHDRAWAL_FAILURE.getStatus());
        callBack.setPay(withDetDTO.getReceivedAmount().toString());
        callBack.setStatusMessage(statusMessage);
        callBack.setBusTradeNo(busTradeNo);
        callBack.setCurrency(withDetDTO.getCurrency());
        callBack.setServiceProviderId(withDetDTO.getServiceProviderId());

        // 更新提现明细条件
        WithdrawalsDetail updateWithdrawalsDetail = new WithdrawalsDetail();
        updateWithdrawalsDetail.setBusTradeNo(busTradeNo);
        updateWithdrawalsDetail.setWithdrawalsTime(DateTimeUtil.getUTCDate());

        WithdrawalsDetail withdrawalsDetail = withdrawalsDetailMapper.selectBybusTradeNo(busTradeNo);

        withdrawalCorrectionImpl.withdrawalFailureHandler(callBack, updateWithdrawalsDetail, withdrawalsDetail);
    }


    /**
     * 更新提现明细信息
     *
     * @param withdrawResponseVO
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateWithdrawalDetailsInfo(String busTradeNo, YunZhangHuWithdrawResponseVO withdrawResponseVO) {
        WithdrawalsDetail withdrawalsDetail = new WithdrawalsDetail();
        withdrawalsDetail.setWithdrawalsOrderId(withdrawResponseVO.getOrderId());

        LambdaUpdateWrapper<WithdrawalsDetail> updateWrapper = Wrappers.lambdaUpdate(WithdrawalsDetail.class);
        updateWrapper.eq(WithdrawalsDetail::getBusTradeNo, busTradeNo);

        return withdrawalsDetailServiceImpl.update(withdrawalsDetail, updateWrapper);
    }

    @NotNull
    private WithdrawalsDetail getWithdrawalsDetail(WithdrawalsDetailDTO withDetDTO, String busTradeNo,
                                                   ServiceProviderDTO serviceProviderDTO) {
        // 插入数据到提现明细表client_withdrawals_detail
        WithdrawalsDetail insertWithDetail = new WithdrawalsDetail();
        insertWithDetail.setWithdrawalsOrderId("0");
        Date nowDate = DateTimeUtil.getUTCDate();
        // 同业务订单号
        insertWithDetail.setId(Long.valueOf(busTradeNo));
        // 账户id
        insertWithDetail.setAccountId(withDetDTO.getAvailableAccountId());
        // 业务订单号
        insertWithDetail.setBusTradeNo(busTradeNo);
        // b端用户id
        insertWithDetail.setBisUserId(serviceProviderDTO.getBisUserId());
        // 收款人
        insertWithDetail.setReceiver(withDetDTO.getReceiver());
        // 收款账户(****0123（xx银行）或者180****01（支付宝）
        insertWithDetail.setReceivingAccount(withDetDTO.getReceivingAccount());
        // 收款账户类型（1.银行卡（企业账户只有该选项）,2.支付宝）
        insertWithDetail.setReceivingAccountType(withDetDTO.getWithdrawalType());
        // 银行名称
        insertWithDetail.setBankName(withDetDTO.getBankName());
        // 发票链接
        insertWithDetail.setInvoiceUrl(withDetDTO.getInvoiceUrl());
        // 到账金额 (仅个人提现有) hugc : 企业提现到账金额跟提现金额一致
        insertWithDetail.setReceivedAmount(withDetDTO.getReceivedAmount());
        // 提现金额
        insertWithDetail.setWithdrawalsAmount(withDetDTO.getWithdrawalsAmount());
        // 扣除金额
        insertWithDetail.setDeductionAmount(withDetDTO.getDeductionAmount());
        // 手续费
        insertWithDetail.setServiceCharge(withDetDTO.getServiceCharge());
        // 税率(只有企业提现有 单位%)
        insertWithDetail.setTaxRate(withDetDTO.getTaxRate());
        // 补差额(税)=提现金额/(1+税率)*(6%-税率)*(1+12%) (仅企业提现)
        insertWithDetail.setTaxDiff(withDetDTO.getTaxDiff());
        // 费率(手续费率 1.企业1%(不固定) 2.个人9.8%)
        insertWithDetail.setChargeRate(withDetDTO.getChargeRate());
        // 状态(0提现中，1提现成功，2提现失败，3退汇）
        insertWithDetail.setStatus(WithdrawalStatusEnum.WITHDRAWING.getStatus());
        // 类型（1企业账号，2个人账号）
        insertWithDetail.setType(withDetDTO.getType());
        // 申请时间
        insertWithDetail.setApplyTime(nowDate);
        insertWithDetail.setUpdateTime(nowDate);
        insertWithDetail.setCreateTime(nowDate);
        insertWithDetail.setDeleted(0);
        return insertWithDetail;
    }

    /**
     * 账号校验
     *
     * @param withDetDTO
     */
    public void accountCheck(WithdrawalsDetailDTO withDetDTO) {
        // 服务商id
        Long serviceProviderId = withDetDTO.getServiceProviderId();
        // 类型（1企业账号，2个人账号）
        Integer type = withDetDTO.getType();
        // 查询该服务商是否已经实名
        List<RealNameAuth> list = realNameAuthService.listByServiceProviderId(serviceProviderId);
        if (CollUtil.isEmpty(list)) {
            log.error("当前服务商:{} 未实名，需重新登录后完成实名认证才能操作", serviceProviderId);
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 遍历list，查找与dto的type匹配的数据
        boolean hasMatchingType = false;
        for (RealNameAuth auth : list) {
            if ((type == 1 && RealNameAuthConstant.BUSINESS_REAL_NAME.equals(auth.getType()))
                    || (type == 2 && RealNameAuthConstant.PERSONAL_REAL_NAME.equals(auth.getType()))) {
                hasMatchingType = true;
                break;
            }
        }

        if (!hasMatchingType) {
            log.error("当前服务商:{} 未完成{}的实名认证，不能继续操作", serviceProviderId, WithdrawalTypeEnum.getDescByType(type));
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        // 查询可用账户信息
        AccountInfoDTO availableAccountInfo = iAccountInfoService.selectProfitAccount(serviceProviderId, withDetDTO.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
        // 冻结账户信息
        AccountInfoDTO frozenAccountInfo = iAccountInfoService.selectProfitAccount(serviceProviderId, withDetDTO.getCurrency(), AccountTypeEnum.ACCOUNT_TYPE_FREEZE);

        // 收款账号是否存在校验
        if (Objects.isNull(availableAccountInfo) || Objects.isNull(frozenAccountInfo)) {
            log.error("服务商id：{}，可用账户或冻结账户不存在", serviceProviderId);
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        Long availableAccountId = availableAccountInfo.getId();
        Long frozenAccountId = frozenAccountInfo.getId();
        withDetDTO.setAvailableAccountId(availableAccountId);
        withDetDTO.setFrozenAccountId(frozenAccountId);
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
