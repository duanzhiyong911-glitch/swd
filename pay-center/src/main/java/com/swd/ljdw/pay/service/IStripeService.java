package com.swd.ljdw.pay.service;

import com.stripe.model.PaymentIntent;

/**
 * Stripe 国际支付逻辑业务类
 * @Author JohnCoding
 * @Date: 2021/10/22 14:30
 */
public interface IStripeService {

    /**
     * 处理成功的支付意图
     * @param paymentIntent
     */
    void handlePaymentIntentSucceeded(PaymentIntent paymentIntent,String balanceTransaction) ;

    /**
     * 解析stripe返回的body 获取内部信息
     * @param body
     * @return
     */
    String analysisBody(String body);

}
