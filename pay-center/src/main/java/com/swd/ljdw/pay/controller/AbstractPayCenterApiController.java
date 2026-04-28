package com.swd.ljdw.pay.controller;

import com.alipay.api.AlipayApiException;
import com.swd.ljdw.pay.config.aliPayConfig.AliPayApiConfig;
import com.swd.ljdw.pay.config.wxPayConfig.WxPayApiConfig;


public abstract class AbstractPayCenterApiController {
    /**
     * 获取微信支付配置
     *
     * @return {@link WxPayApiConfig} 微信支付配置
     */
    public abstract WxPayApiConfig getWxApiConfig();

    /**
     * 获取支付宝配置
     *
     * @return {@link AliPayApiConfig} 支付宝配置
     * @throws AlipayApiException 支付宝 Api 异常
     */
    public abstract AliPayApiConfig getAliApiConfig() throws AlipayApiException;
}
