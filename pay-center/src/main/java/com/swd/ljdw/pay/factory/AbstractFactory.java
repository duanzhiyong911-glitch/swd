package com.swd.ljdw.pay.factory;

import com.swd.ljdw.pay.service.AliPlatFormService;
import com.swd.ljdw.pay.service.WxPlatFormService;

public abstract class AbstractFactory {
    //微信支付配置工厂
    public abstract WxPlatFormService getWxConfig(Integer platForm);

    //支付宝支付配置工厂
    public abstract AliPlatFormService getAliConfig(Integer platForm);

    //Stripe支付配置工厂

}
