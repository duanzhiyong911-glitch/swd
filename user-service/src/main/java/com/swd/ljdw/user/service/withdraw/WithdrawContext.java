package com.swd.ljdw.user.service.withdraw;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.constant.WithdrawalChannelTypeEnum;
import com.swd.ljdw.user.constant.WithdrawalChargeRateEnum;
import com.swd.ljdw.user.constant.WithdrawalTypeEnum;
import com.swd.ljdw.user.entity.pojo.CallbackDTO;
import com.swd.ljdw.user.entity.pojo.YzhCallBack;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetail;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetailDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.GetOrderResponse;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.WithdrawalsDetailMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author ch
 * @since 2023年7月31日
 * 提现策略上下文
 */
@Slf4j
@Service
public class WithdrawContext {
    private static final String fail = "FAIL";

    /**
     * 提现实现策略
     */
    private WithdrawalStrategy withdrawalStrategy;

    /**
     * 回调实现策略
     */
    private YunZhangHuAbstractWithdrawalCallBackStrategy platformWithdrawalCallBackStrategy;

    @Autowired
    private BankCardWithdrawalStrategyImpl bankCardWithdrawalStrategyImpl;

    @Autowired
    private AlipayWithdrawalStrategyImpl alipayWithdrawalStrategyImpl;

    @Autowired
    private EnterpriseWithdrawalStrategyImpl enterpriseWithdrawalStrategyImpl;

    @Autowired
    private YunZhangHuWithdrawalCorrectionImpl yunZhangHuWithdrawalCorrectionImpl;

    @Autowired
    private WithdrawalsDetailMapper withdrawalsDetailMapper;

    public void setWithdrawalStrategy(WithdrawalStrategy withdrawalStrategy) {
        this.withdrawalStrategy = withdrawalStrategy;
    }

    public void setPlatformWithdrawalCallBackStrategy(YunZhangHuAbstractWithdrawalCallBackStrategy platformWithdrawalCallBackStrategy) {
        this.platformWithdrawalCallBackStrategy = platformWithdrawalCallBackStrategy;
    }

    /**
     * 提现方法
     *
     * @param withdrawalsDetailDTO
     * @return
     */
    public JsonResult withdraw(WithdrawalsDetailDTO withdrawalsDetailDTO) {
        // 个人提现
        if (withdrawalsDetailDTO.getType().equals(WithdrawalTypeEnum.PERSONAL_WITHDRAWAL.getType())) {
            //提现金额不能为空
            BigDecimal withdrawalsAmount = withdrawalsDetailDTO.getWithdrawalsAmount();
            if(withdrawalsAmount == null){
                throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
            }
            // 后端设置费率9.8%
            withdrawalsDetailDTO.setChargeRate(WithdrawalChargeRateEnum.PERSONAL_CHARGE_RATE.getRatePercentage());
            // 银行卡
            if (WithdrawalChannelTypeEnum.BANK_CARD.getType().equals(withdrawalsDetailDTO.getWithdrawalType())) {
                setWithdrawalStrategy(bankCardWithdrawalStrategyImpl);
            }
            // 支付宝
            if (WithdrawalChannelTypeEnum.ALIPAY.getType().equals(withdrawalsDetailDTO.getWithdrawalType())) {
                setWithdrawalStrategy(alipayWithdrawalStrategyImpl);
            }
        }
        // 企业提现
        if (withdrawalsDetailDTO.getType().equals(WithdrawalTypeEnum.ENTERPRISE_WITHDRAWAL.getType())) {
            // 后端设置费率1%
            withdrawalsDetailDTO.setChargeRate(WithdrawalChargeRateEnum.ENTERPRISE_CHARGE_RATE.getRatePercentage());
            setWithdrawalStrategy(enterpriseWithdrawalStrategyImpl);
        }
        return withdrawalStrategy.withdraw(withdrawalsDetailDTO);
    }


    /**
     * 回调方法
     *
     * @param callbackDTO
     * @return
     */
    public String callbackNotification(CallbackDTO callbackDTO) {
        log.info("回调请求参数{}", callbackDTO.getParam());
        setPlatformWithdrawalCallBackStrategy(yunZhangHuWithdrawalCorrectionImpl);
        if (StrUtil.isBlank(callbackDTO.getParam())) {
            return fail;
        }
        YzhCallBack callBack = platformWithdrawalCallBackStrategy.decode(callbackDTO.getParam());
        if (callBack == null) {
            return fail;
        }
        return platformWithdrawalCallBackStrategy.callbackNotification(callBack);
    }


    /**
     * 查询并更新订单信息
     * @param busTradeNo
     * @return
     */
    public WithdrawalsDetail getAndUpdateOrderInfo(String busTradeNo) {
        setPlatformWithdrawalCallBackStrategy(yunZhangHuWithdrawalCorrectionImpl);
        platformWithdrawalCallBackStrategy.updateOrderInfo(busTradeNo);
        return withdrawalsDetailMapper.selectBybusTradeNo(busTradeNo);
    }


    /**
     * 查询云账户订单信息
     * @param busTradeNo
     * @return
     */
    public GetOrderResponse getOrderInfoByOrderId(String busTradeNo) {
        setPlatformWithdrawalCallBackStrategy(yunZhangHuWithdrawalCorrectionImpl);
        return platformWithdrawalCallBackStrategy.getOrderInfoByOrderId(busTradeNo);
    }
}
