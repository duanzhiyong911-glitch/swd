package com.swd.ljdw.pay.factory;

import com.swd.ljdw.pay.constant.PayType;
import com.swd.ljdw.pay.factory.impl.AliPlatFormFactory;
import com.swd.ljdw.pay.factory.impl.WxPlatFormFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PayFactoryProducer {

    @Autowired
    private WxPlatFormFactory wxPlatFormFactory;
    @Autowired
    private AliPlatFormFactory aliPlatformFactory;

    public AbstractFactory getPayFactory(String payType){
        //微信
        if (payType.equals(PayType.WXPay.getType())){
            return  wxPlatFormFactory;
        }
        //支付宝
        if (payType.equals(PayType.AliPay.getType())) {
            return aliPlatformFactory;
        }
        //Stripe
        return null;
    }
}
