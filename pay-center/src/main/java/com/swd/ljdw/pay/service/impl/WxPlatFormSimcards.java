package com.swd.ljdw.pay.service.impl;

import com.swd.ljdw.pay.config.wxPayConfig.WxPayApiConfig;
import com.swd.ljdw.pay.entity.po.WxPayBean;
import com.swd.ljdw.pay.service.WxPlatFormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WxPlatFormSimcards implements WxPlatFormService {

    @Autowired
    WxPayBean wxPayBean;

    private static WxPayApiConfig wxPayApiSIMCARDSConfig;

    @Override
    public WxPayApiConfig createConfig() {
        if (wxPayApiSIMCARDSConfig == null){
            synchronized (this){
                if (wxPayApiSIMCARDSConfig == null){
                    wxPayApiSIMCARDSConfig = WxPayApiConfig.builder()
                            .appId(wxPayBean.getAppId())
                            .mchId(wxPayBean.getMchId())
                            .partnerKey(wxPayBean.getPartnerKey())
                            .certPath(wxPayBean.getCertPath())
                            .domain(wxPayBean.getDomain())
                            .build();
                }
            }
        }

        return wxPayApiSIMCARDSConfig;
    }
}
