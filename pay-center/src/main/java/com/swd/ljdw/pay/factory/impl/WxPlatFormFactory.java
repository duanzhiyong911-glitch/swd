package com.swd.ljdw.pay.factory.impl;


import com.swd.ljdw.pay.constant.PlatformTypeEnum;
import com.swd.ljdw.pay.factory.AbstractFactory;
import com.swd.ljdw.pay.service.WxPlatFormService;
import com.swd.ljdw.pay.service.AliPlatFormService;
import com.swd.ljdw.pay.service.impl.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class WxPlatFormFactory extends AbstractFactory {

    @Autowired
    WxPlatFormSimcards wxPlatFormSimcards;
    @Autowired
    WxPlatFormLJDW wxPlatFormLJDW;
    @Autowired
    WxPlatFormIOTlink wxPlatFormIOTlink;
    @Autowired
    WxPlatFormClientDWJL wxPlatFormClientDWJL;
    @Autowired
    WxPlatFormSaas wxPlatFormSaas;

    @Override
    public WxPlatFormService getWxConfig(Integer platForm) {
//        if (platForm.equals(PlatformTypeEnum.SIMCARD.getPlatformType())){
//            return wxPlatFormSimcards;
//        }
//        if (platForm.equals(PlatformTypeEnum.LJDW.getPlatformType())){
//            return wxPlatFormLJDW;
//        }
//        if (platForm.equals(PlatformTypeEnum.CLIENT.getPlatformType())){
//            return wxPlatFormLJDW;
//        }
//        if (platForm.equals(PlatformTypeEnum.CLIENTDWJLL.getPlatformType())){
//            return wxPlatFormClientDWJL;
//        }
        if (platForm.equals(PlatformTypeEnum.SAAS.getPlatformType())) {
            return wxPlatFormSaas;
        }
        if (platForm.equals("102")){
            return wxPlatFormIOTlink;
        }
        return null;
    }

    @Override
    public AliPlatFormService getAliConfig(Integer platForm) {
        return null;
    }
}
