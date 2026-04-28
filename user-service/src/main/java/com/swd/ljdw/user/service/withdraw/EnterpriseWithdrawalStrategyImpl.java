package com.swd.ljdw.user.service.withdraw;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.constant.WithdrawalStatusEnum;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.enums.AccountTypeEnum;
import com.swd.ljdw.user.enums.TradeTypeEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.WithdrawalsDetailMapper;
import com.swd.ljdw.user.oss.AliOSSUtil;
import com.swd.ljdw.user.service.IAccountInfoService;
import com.swd.ljdw.user.service.IWithdrawalsDetailService;
import com.swd.ljdw.user.service.impl.AccountInoutDetailServiceImpl;
import com.swd.ljdw.base.core.util.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * @author ch
 * @since 2023年7月31日
 * 企业提现
 */
@Slf4j
@Service
public class EnterpriseWithdrawalStrategyImpl extends WithdrawalCommonServiceImpl implements WithdrawalStrategy{

    @Autowired
    private WithdrawalsDetailMapper withdrawalsDetailMapper;

    @Autowired
    private IAccountInfoService iAccountInfoService;

    @Autowired
    private WithdrawalCommonServiceImpl withdrawalCommonServiceImpl;

    @Autowired
    private IWithdrawalsDetailService iWithdrawalsDetailService;

    @Autowired
    private AccountInoutDetailServiceImpl accountInoutDetailServiceImpl;

    @Override
    public JsonResult withdraw(WithdrawalsDetailDTO withDetDTO) {
        log.info("[企业]提现入参：{}", JSONObject.toJSONString(withDetDTO));
        // 前置校验
        captchaCheck(withDetDTO.getUuid(), withDetDTO.getPhone(), withDetDTO.getVerificationCode());
        accountCheck(withDetDTO);
        try {
            getLock(withDetDTO.getServiceProviderId());
            // 条件校验
            conditionalCheck(withDetDTO);

            String orderId = snowflakeId().toString();
            // 业务订单号
            String busTradeNo = orderId;
            WithdrawalCommonServiceImpl bean = ApplicationContextUtils.getBean("withdrawalCommonServiceImpl",WithdrawalCommonServiceImpl.class);

            // 查询发票是否在阿里云OSS服务器
            Assert.notNull(withDetDTO.getInvoiceUrl(), DetailedErrorType.PARAM_IS_NULL);
            if (!AliOSSUtil.isFileExist(withDetDTO.getInvoiceUrl())){
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            // 收支明细保存：一个是提现冻结，另外一个是手续费冻结（client_account_inout_detail）
            // 提现明细新增提现中记录 client_withdrawals_detail
            bean.recordDataPersistence(withDetDTO, busTradeNo);
            return JsonResponseUtil.succ("企业提现申请成功");
        }finally {
            unLock(withDetDTO.getServiceProviderId());
        }

    }

    @Transactional(rollbackFor = Exception.class)
    public int enterpriseUpdate(WithdrawalsDetailUpdateDTO withdrawalsDetailUpdateDTO) {
        // 提现明细表主键id
        Long withdrawalsDetailId = withdrawalsDetailUpdateDTO.getId();
        /** 根据主键id查询提现明细表client_withdrawals_detail */
        LambdaQueryWrapper<WithdrawalsDetail> queryWrapper = Wrappers.lambdaQuery(WithdrawalsDetail.class);
        queryWrapper.eq(WithdrawalsDetail::getId, withdrawalsDetailId);
        WithdrawalsDetail withdrawalsDetail = withdrawalsDetailMapper.selectById(withdrawalsDetailId);
        // 可用账户id
        Long availableAccountId = withdrawalsDetail.getAccountId();
        // 业务订单号
        String busTradeNo = withdrawalsDetail.getBusTradeNo();
        /** 根据可用账户id查询账户信息表client_account_info获取可用账户信息 */
        LambdaQueryWrapper<AccountInfo> accountInfoWrapper = Wrappers.lambdaQuery(AccountInfo.class);
        accountInfoWrapper.eq(AccountInfo::getId, availableAccountId);
        accountInfoWrapper.eq(AccountInfo::getDeleted, 0);
        AccountInfo availableAccountInfo = iAccountInfoService.getOne(accountInfoWrapper);
        // 可用账户姓名
        String availableAccountName = availableAccountInfo.getName();
        // 可用账户币种
        String currency = availableAccountInfo.getCurrency();
        // 服务商id
        Long entId = availableAccountInfo.getEntId();
        /** 根据服务商id、币种查询账户信息表client_account_info获取冻结账户信息 */
        AccountInfoDTO freezeAccountInfo = iAccountInfoService.selectProfitAccount(entId, currency, AccountTypeEnum.ACCOUNT_TYPE_FREEZE);
        // 冻结账户id
        Long freezeAccountId = freezeAccountInfo.getId();
        // 冻结账户姓名
        String freezeAccountName = freezeAccountInfo.getName();
        /** 平台可用账号 */
        AccountInfoDTO platformAccountInfoDTO = iAccountInfoService.selectProfitAccount(1L, currency, AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
        // 平台可用账号id
        Long platformAccountId = platformAccountInfoDTO.getId();
        // 平台可用账号姓名
        String platformAccountName = platformAccountInfoDTO.getName();
        /**
         * 假设可用账户余额101元，提现100元，企业提现费率1%，手续费1元，扣除金额101元
         * 提现时可用账户余额扣除101元，剩余0元。冻结账户余额分别添加提现金额100元、手续费1元，剩余101元
         */
        // 提现金额 100元
        BigDecimal withdrawalsAmount = withdrawalsDetail.getWithdrawalsAmount();
        // 手续费 1元
        BigDecimal serviceCharge = withdrawalsDetail.getServiceCharge();
        // 扣除金额 101元
        BigDecimal deductionAmount = withdrawalsDetail.getDeductionAmount();
        // 补差额，为null设置0元
        BigDecimal taxDiff = withdrawalsDetail.getTaxDiff();
        if(null == taxDiff){
            taxDiff = BigDecimal.ZERO;
        }
        // 可用账户余额 0元
        BigDecimal availableBalance = availableAccountInfo.getBalance();
        // 冻结账户余额 101元
        BigDecimal freezeBalance = freezeAccountInfo.getBalance();
        // 平台可用账号余额
        BigDecimal platformAccountBalance = platformAccountInfoDTO.getBalance();
        // 状态(0提现中，1提现成功，2提现失败，3退汇, 4不退汇)
        Integer status = withdrawalsDetailUpdateDTO.getStatus();
        try {
            withdrawalCommonServiceImpl.getLock(entId);
            // 收支明细表处理 client_account_inout_detail
            // 提现成功
            if (status.equals(WithdrawalStatusEnum.SUCCESSFUL_WITHDRAWAL.getStatus())) {
                log.info("========================企业提现成功处理收支明细====================================");
                // ===========================================start保存冻结账号支出明细记录=============================================
                /**
                 * 保存三条冻结账号支出明细记录：一条是解冻手续费，一条是解冻提现金额，一条是补差额支出（client_account_inout_detail）
                 * 解冻提现金额记录：冻结账户余额101元减去提现金额100元，剩余1元
                 */
                BigDecimal freezeBalance1 = freezeBalance.subtract(withdrawalsAmount);
                // 插入提现到账解冻数据到收支明细表 client_account_inout_detail
                // 设置交易类型：提现到账解冻。收支类型：支出
                AccountInoutDetail freezeWithdrawal = setAccountInoutDetail(freezeBalance1, withdrawalsAmount,
                        currency, String.valueOf(withdrawalsDetailId), freezeAccountId, freezeAccountName,
                        TradeTypeEnum.WITHDRAW_SUCCEED_UNFREEZING.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT);
                if (null != freezeWithdrawal) {
                    log.debug("业务订单号：{}，保存冻结账户==企业提现到账解冻==收支明细：{}", busTradeNo, JSONObject.toJSONString(freezeWithdrawal));
                    log.info("业务订单号：{}，冻结账户id：{},支出-提现到账解冻金额：{}", busTradeNo, freezeAccountId, withdrawalsAmount);
                }
                /** 解冻手续费记录：冻结账户余额1元减去手续费1元，剩余0元 */
                BigDecimal freezeBalance2 = freezeBalance1.subtract(serviceCharge);
                // 插入提现手续费解冻数据到收支明细表 client_account_inout_detail
                // 设置交易类型：提现手续费解冻。收支类型：支出
                AccountInoutDetail freezeServiceCharge = setAccountInoutDetail(freezeBalance2, serviceCharge,
                        currency, String.valueOf(withdrawalsDetailId), freezeAccountId, freezeAccountName,
                        TradeTypeEnum.WITHDRAW_COMMISSION_SUCCEED_UNFREEZING.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT);
                if (null != freezeServiceCharge) {
                    log.debug("业务订单号：{}，保存冻结账户==企业提现到账手续费解冻==收支明细：{}",busTradeNo, JSONObject.toJSONString(freezeServiceCharge));
                    log.info("业务订单号：{}，冻结账户id：{},提现到账手续费解冻金额：{}",busTradeNo, freezeAccountId, serviceCharge.toString());
                }
                /** 补差额支出记录 */
                BigDecimal freezeBalance3 = freezeBalance2.subtract(taxDiff);
                // 插入补差额支出数据到收支明细表 client_account_inout_detail
                // 设置交易类型：解冻补差额。收支类型：支出
                AccountInoutDetail freezeTaxDiff = setAccountInoutDetail(freezeBalance3, taxDiff,
                        currency, String.valueOf(withdrawalsDetailId), freezeAccountId, freezeAccountName,
                        TradeTypeEnum.OUT_TAX_DIFF_FREEZE.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT);
                if (null != freezeTaxDiff) {
                    log.debug("业务订单号：{}，保存冻结账户==企业提现补差额支出==收支明细：{}",busTradeNo, JSONObject.toJSONString(taxDiff));
                    log.info("业务订单号：{}，冻结账户id：{},补差额支出金额：{}",busTradeNo, freezeAccountId, taxDiff.toString());
                }

                // ===========================================end保存冻结账号支出明细记录=============================================
                /** 扣除冻结账户余额 */
                int freezeRes = iAccountInfoService.subBalance(freezeAccountId, deductionAmount);
                if (freezeRes > 0) {
                    log.info("业务订单号：{}，冻结账户id：{}==扣除==冻结余额：{}", busTradeNo, freezeAccountId, deductionAmount.toString());
                }
                // ===========================================start保存平台账户收入明细=============================================
                // 平台账号生成一条状态为收入-手续费的收支明细
                BigDecimal platformAccountBalance1 = platformAccountBalance.add(serviceCharge);
                AccountInoutDetail platformAccountInoutDetail = setAccountInoutDetail(platformAccountBalance1, serviceCharge,
                        currency, String.valueOf(withdrawalsDetailId), platformAccountId, platformAccountName,
                        TradeTypeEnum.SERVICE_CHARGE.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
                if(null != platformAccountInoutDetail){
                    log.debug("业务订单号：{}，保存平台账户==收入-手续费==收支明细：{}", busTradeNo, JSONObject.toJSONString(platformAccountInoutDetail));
                    log.info("业务订单号：{}，平台账户id：{},收入-手续费金额：{}", busTradeNo, platformAccountId, serviceCharge.toString());
                }
                // 平台账号生成一条状态为收入-补差额的收支明细
                BigDecimal platformAccountBalance2 = platformAccountBalance1.add(taxDiff);
                AccountInoutDetail platformTaxDiff = setAccountInoutDetail(platformAccountBalance2, taxDiff,
                        currency, String.valueOf(withdrawalsDetailId), platformAccountId, platformAccountName,
                        TradeTypeEnum.IN_TAX_DIFF.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
                if(null != platformTaxDiff){
                    log.debug("业务订单号：{}，保存平台账户==收入-补差额==收支明细：{}", busTradeNo, JSONObject.toJSONString(platformTaxDiff));
                    log.info("业务订单号：{}，平台账户id：{},收入-补差额：{}", busTradeNo, platformAccountId, taxDiff.toString());
                }

                // ===========================================end保存平台账户收入明细=============================================
                /** 将手续费、补差额增加到平台账号余额 */
                BigDecimal addMount = serviceCharge.add(taxDiff);
                int platformRes = iAccountInfoService.addBalance(platformAccountInfoDTO, addMount);
                if (platformRes > 0) {
                    log.info("业务订单号：{}，平台账户id：{} 新增余额成功：{}", busTradeNo, platformAccountId, JSONObject.toJSONString(addMount));
                }
            }
            // 提现失败
            if (status.equals(WithdrawalStatusEnum.WITHDRAWAL_FAILURE.getStatus())) {
                log.info("========================提现失败处理====================================");
                // ===========================================start保存冻结账号支出明细记录==========================================
                /**
                 * 保存三条冻结账号支出明细记录：一条是提现失败手续费解冻，一条是提现失败解冻，一条冻结补差额支出（client_account_inout_detail）
                 * 提现失败解冻金额：冻结账户余额101元减去提现金额100元，剩余1元
                 */
                BigDecimal freezeBalance1 = freezeBalance.subtract(withdrawalsAmount);
                // 插入提现到账解冻数据到收支明细表 client_account_inout_detail
                // 设置交易类型：提现失败解冻。收支类型：支出
                AccountInoutDetail freezeWithdrawal = setAccountInoutDetail(freezeBalance1, withdrawalsAmount,
                        currency, String.valueOf(withdrawalsDetailId), freezeAccountId, freezeAccountName,
                        TradeTypeEnum.WITHDRAW_FAIL_UNFREEZING.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT);
                if (null != freezeWithdrawal) {
                    log.info("业务订单号：{}，账号id：{},提现失败解冻金额：{} ", busTradeNo, freezeAccountId, withdrawalsAmount.toString());
                }
                /** 解冻手续费记录：冻结账户余额1元减去手续费1元，剩余0元 */
                BigDecimal freezeBalance2 = freezeBalance1.subtract(serviceCharge);
                // 插入提现手续费解冻数据到收支明细表 client_account_inout_detail
                // 设置交易类型：提现失败手续费解冻。收支类型：支出
                AccountInoutDetail freezeServiceCharge = setAccountInoutDetail(freezeBalance2, serviceCharge,
                        currency, String.valueOf(withdrawalsDetailId), freezeAccountId, freezeAccountName,
                        TradeTypeEnum.WITHDRAWAL_FAILURE_FEE_UNFROZEN.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT);
                if (null != freezeServiceCharge) {
                    log.info("业务订单号：{}，账号id：{},提现失败手续费解冻金额：{} ", busTradeNo, freezeAccountId, serviceCharge.toString());
                }
                /** 冻结补差额支出记录 */
                BigDecimal freezeBalance3 = freezeBalance2.subtract(taxDiff);
                // 插入冻结补差额支出数据到收支明细表 client_account_inout_detail
                // 设置交易类型：冻结补差额。收支类型：支出
                AccountInoutDetail freezeTaxDiff = setAccountInoutDetail(freezeBalance3, taxDiff,
                        currency, String.valueOf(withdrawalsDetailId), freezeAccountId, freezeAccountName,
                        TradeTypeEnum.OUT_TAX_DIFF_FREEZE.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT);
                if (null != freezeTaxDiff) {
                    log.info("业务订单号：{}，账号id：{},冻结补差额支出金额：{} ", busTradeNo, freezeAccountId, taxDiff.toString());
                }
                // ===========================================end保存冻结账号支出明细记录=============================================
                /** 扣除冻结账户余额 */
                int freezeRes = iAccountInfoService.subBalance(freezeAccountId, deductionAmount);
                if (freezeRes > 0) {
                    log.info("业务订单号：{}，冻结账户id：{}==扣除==冻结余额：{}", busTradeNo, freezeAccountId, deductionAmount.toString());
                }
                // ===========================================start保存可用账号收入明细记录=============================================
                /** 保存可用账户收支记录，收入-提现到账 （client_account_inout_detail）
                 *  收入-提现到账金额：可用账户余额0元加上提现金额100元，剩余100元
                 */
                BigDecimal availableBalance1 = availableBalance.add(withdrawalsAmount);
                // 插入提现到账数据到收支明细表
                // 交易类型：提现到账。收支类型：收入
                AccountInoutDetail availableWithdrawalsAmount = setAccountInoutDetail(availableBalance1, withdrawalsAmount,
                        currency, String.valueOf(withdrawalsDetailId), availableAccountId, availableAccountName,
                        TradeTypeEnum.WITHDRAW_IN_ACCOUNT.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
                if (null != availableWithdrawalsAmount) {
                    log.debug("业务订单号：{}，保存可用账户==收入-提现到账==收支明细：{}", busTradeNo, JSONObject.toJSONString(availableWithdrawalsAmount));
                    log.info("业务订单号：{}，可用账户id：{},收入-提现到账金额：{}", busTradeNo, availableAccountId, withdrawalsAmount.toString());
                }
                /** 收入-补差额 */
                BigDecimal availableBalance2 = availableBalance1.add(taxDiff);
                // 插入收入补差额记录到收支明细表
                // 交易类型：补差额。收支类型：收入
                AccountInoutDetail availableTaxDiff = setAccountInoutDetail(availableBalance2, taxDiff,
                        currency, String.valueOf(withdrawalsDetailId), availableAccountId, availableAccountName,
                        TradeTypeEnum.IN_TAX_DIFF.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
                if (null != availableTaxDiff) {
                    log.debug("业务订单号：{}，保存可用账户==收入-补差额==收支明细：{}", busTradeNo, JSONObject.toJSONString(availableTaxDiff));
                    log.info("业务订单号：{}，可用账户id：{},收入-补差额：{}", busTradeNo, availableAccountId, taxDiff.toString());
                }
                // ===========================================end保存可用账号收入明细记录=============================================

                /** 新增可用账户余额，加回的金额是提现金额+补差额，不是扣除金额，因为企业提现不退回手续费，所以不加手续费 */
                AccountInfoDTO availableAccountInfoDTO = iAccountInfoService.selectProfitAccount(entId, currency, AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
                BigDecimal addMount = withdrawalsAmount.add(taxDiff);
                int availableRes = iAccountInfoService.addBalance(availableAccountInfoDTO, addMount);
                if (availableRes > 0) {
                    log.info("业务订单号：{}，可用账户id：{} 新增余额成功：{}", busTradeNo, availableAccountId, JSONObject.toJSONString(addMount));
                }
                // ===========================================start保存平台账户收入明细=============================================
                // 平台账号生成一条状态为收入-手续费的收支明细
                BigDecimal platformAccountBalance1 = platformAccountBalance.add(serviceCharge);
                AccountInoutDetail platformAccountInoutDetail = setAccountInoutDetail(platformAccountBalance1, serviceCharge,
                        currency, String.valueOf(withdrawalsDetailId), platformAccountId, platformAccountName,
                        TradeTypeEnum.SERVICE_CHARGE.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
                if(null != platformAccountInoutDetail){
                    log.debug("业务订单号：{}，保存平台账户==收入-手续费==收支明细：{}", busTradeNo, JSONObject.toJSONString(platformAccountInoutDetail));
                    log.info("业务订单号：{}，平台账户id：{},收入-手续费金额：{}", busTradeNo, platformAccountId, serviceCharge.toString());
                }
                // ===========================================end保存平台账户收入明细=============================================
                /** 将手续费增加到平台账号余额 */
                int platformRes = iAccountInfoService.addBalance(platformAccountInfoDTO, serviceCharge);
                if (platformRes > 0) {
                    log.info("业务订单号：{}，平台账户id：{} 新增余额成功：{}", busTradeNo, platformAccountId, JSONObject.toJSONString(serviceCharge));
                }
            }
            // 退汇
            if (status.equals(WithdrawalStatusEnum.RETURN_REMITTANCE.getStatus())) {
                log.info("========================退汇处理====================================");
                // ===========================================start保存平台可用账户支出明细=============================================
                /** 平台账户支出-补差额 */
                BigDecimal platformAccountBalance1 = platformAccountBalance.subtract(taxDiff);
                AccountInoutDetail platformTaxDiff = setAccountInoutDetail(platformAccountBalance1, taxDiff,
                        currency, String.valueOf(withdrawalsDetailId), platformAccountId, platformAccountName,
                        TradeTypeEnum.OUT_TAX_DIFF.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT);
                if (null != platformTaxDiff) {
                    log.debug("业务订单号：{}，保存平台账户==支出-补差额==收支明细：{}", busTradeNo, JSONObject.toJSONString(platformTaxDiff));
                    log.info("业务订单号：{}，平台账户id：{},支出-补差额：{}", busTradeNo, platformAccountId, taxDiff.toString());
                }
                // ===========================================end保存平台可用账户支出明细=============================================
                /** 将平台账号余额减去补差额 */
                int platformRes = iAccountInfoService.subBalance(platformAccountId, taxDiff);
                if (platformRes > 0) {
                    log.info("业务订单号：{}，平台账户id：{} 减去补差额成功：{}", busTradeNo, platformAccountId, JSONObject.toJSONString(taxDiff));
                }
                // ===========================================start保存可用账户收入明细=============================================
                // 退回正常提现金额+补差额，企业提现不退回手续费
                /**
                 * 保存可用账户收入明细记录：收入-退汇
                 * 可用账户余额0元，添加提现金额100元，手续费1元不添加
                 */
                BigDecimal availableBalance1 = availableBalance.add(withdrawalsAmount);
                // 插入提现金额数据到收支明细表 client_account_inout_detail
                // 交易类型：退汇。 收支类型：收入
                AccountInoutDetail availableWithdrawal = setAccountInoutDetail(availableBalance1, withdrawalsAmount,
                        currency, String.valueOf(withdrawalsDetailId), availableAccountId, availableAccountName,
                        TradeTypeEnum.RETURN_REMITTANCE.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
                if (null != availableWithdrawal) {
                    log.info("业务订单号：{}，可用账户id：{},收入-退汇-金额：{}", busTradeNo, availableAccountId, withdrawalsAmount.toString());
                }
                /**
                 * 收入-补差额
                 */
                BigDecimal availableBalance2 = availableBalance1.add(taxDiff);
                // 插入收入-补差额数据到收支明细表 client_account_inout_detail
                // 交易类型：补差额。 收支类型：收入
                AccountInoutDetail availableTaxDiff = setAccountInoutDetail(availableBalance2, taxDiff,
                        currency, String.valueOf(withdrawalsDetailId), availableAccountId, availableAccountName,
                        TradeTypeEnum.IN_TAX_DIFF.getTradeType(), ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
                if (null != availableTaxDiff) {
                    log.info("业务订单号：{}，可用账户id：{},收入-补差额：{}", busTradeNo, availableAccountId, taxDiff.toString());
                }
                // ===========================================end保存可用账户收入明细=============================================

                AccountInfoDTO availableAccountInfoDTO = new AccountInfoDTO();
                BeanUtils.copyProperties(availableAccountInfo, availableAccountInfoDTO);
                // 新增可用账户余额
                BigDecimal addMount = withdrawalsAmount.add(taxDiff);
                int freezeRes = iAccountInfoService.addBalance(availableAccountInfoDTO, addMount);
                if (freezeRes > 0) {
                    log.info("业务订单号：{}，可用账户id：{}==新增==可用余额：{}", busTradeNo, availableAccountId, addMount.toString());
                }
            }
            // 修改提现明细表 client_withdrawals_detail
            return iWithdrawalsDetailService.update(withdrawalsDetailUpdateDTO);
        } finally {
            withdrawalCommonServiceImpl.unLock(entId);
        }
    }

    private void conditionalCheck(WithdrawalsDetailDTO withDetDTO) {
        // 校验验证码
        captchaCheck(withDetDTO.getUuid(), withDetDTO.getPhone(), withDetDTO.getVerificationCode());

        // 金额计算校验，金额超出可用余额等
        calculateTheWithdrawalAmount(withDetDTO);
    }

    public AccountInoutDetail setAccountInoutDetail(BigDecimal balance, BigDecimal amount, String currency,
                                                    String busTradeNo, Long accountId, String accountName,
                                                    Integer tradeType, Integer inOutType){
        AccountInoutDetail accountInoutDetail = new AccountInoutDetail();
//        accountInoutDetail.setId(snowflakeId());
        accountInoutDetail.setBusTradeNo(busTradeNo);
        // 余额
        accountInoutDetail.setBalance(balance);
        // 收支金额
        accountInoutDetail.setAmount(amount);
        // 币种
        accountInoutDetail.setCurrency(currency);
        // 设置交易类型
        accountInoutDetail.setTradeType(tradeType);
        // 收支类型
        accountInoutDetail.setInOutType(inOutType);
        accountInoutDetail.setAccountId(accountId);
        accountInoutDetail.setAccountName(accountName);
//        accountInoutDetail.setCreateTime(DateTimeUtil.getUTCDate());
//        accountInoutDetail.setUpdateTime(DateTimeUtil.getUTCDate());
        // 插入数据到收支明细表 client_account_inout_detail
        boolean save = accountInoutDetailServiceImpl.save(accountInoutDetail);
        if (save){
            return accountInoutDetail;
        }else{
            return null;
        }
    }
}
