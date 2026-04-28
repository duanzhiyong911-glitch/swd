package com.swd.ljdw.function.pack.strategy.saas.pay.common;

import com.swd.ljdw.function.pack.entity.po.SaasPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;

import java.math.BigDecimal;

/**
 * @author zcone
 */
public interface SaasPaymentCommonService {

    /**
     * 向支付中心发起支付
     * @param describe 描述
     * @param totalAmount 订单金额
     * @param payType 支付类型
     * @return PayCenterResult
     */
    PayCenterResult callPay(String describe, String totalAmount, Integer payType);

    /**
     * 向支付中心发起查询订单
     * @param outTradeNo 支付贸易号
     * @return PayCenterResult
     */
    PayCenterResult queryPayStatusToPayCenter(String outTradeNo);

    /**
     * 添加支付信息
     * @param amount 支付金额
     * @param payType 支付类型
     * @param outTradeNo 支付贸易号
     * @return SaasPayment
     */
    SaasPayment savePayment(BigDecimal amount, Integer payType, String outTradeNo);

}
