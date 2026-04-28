package com.swd.ljdw.pay.factory.impl;

import com.swd.ljdw.pay.constant.PlatformTypeEnum;
import com.swd.ljdw.pay.factory.AbstractFactory;
import com.swd.ljdw.pay.service.AliPlatFormService;
import com.swd.ljdw.pay.service.WxPlatFormService;
import com.swd.ljdw.pay.service.impl.AliPlatFormSaas;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author zcone
 */
@Component
public class AliPlatFormFactory extends AbstractFactory {

//    @Autowired
//    AliPlatFormSimcards aliPlatFormSimcards;
    @Autowired
    AliPlatFormSaas aliPlatFormSaas;

    @Override
    public WxPlatFormService getWxConfig(Integer platForm) {
        return null;
    }

    @Override
    public AliPlatFormService getAliConfig(Integer platForm) {
//        if (platForm.equals(PlatformTypeEnum.SIMCARD.getPlatformType())){
//            return aliPlatFormSimcards;
//        }
        if (platForm.equals(PlatformTypeEnum.SAAS.getPlatformType())){
            return aliPlatFormSaas;
        }
        return null;
    }
}
