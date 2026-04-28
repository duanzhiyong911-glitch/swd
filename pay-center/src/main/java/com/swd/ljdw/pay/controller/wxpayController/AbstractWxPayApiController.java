package com.swd.ljdw.pay.controller.wxpayController;


import com.swd.ljdw.pay.config.wxPayConfig.WxPayApiConfig;

public abstract class AbstractWxPayApiController {
    /**
     * 获取微信支付配置
     *
     * @return {@link WxPayApiConfig} 微信支付配置
     */
    public abstract WxPayApiConfig getApiConfig();
}
