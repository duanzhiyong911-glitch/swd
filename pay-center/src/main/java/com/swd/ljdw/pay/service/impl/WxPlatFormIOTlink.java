package com.swd.ljdw.pay.service.impl;


import com.swd.ljdw.pay.config.wxPayConfig.WxPayApiConfig;
import com.swd.ljdw.pay.entity.po.WxPayBean2;
import com.swd.ljdw.pay.service.WxPlatFormService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WxPlatFormIOTlink implements WxPlatFormService {

    @Autowired
    WxPayBean2 wxPayBean2;

    private static WxPayApiConfig wxPayApiIOTLinkConfig;

    @Override
    public WxPayApiConfig createConfig() {
        if (wxPayApiIOTLinkConfig == null){
            synchronized (this){
                if (wxPayApiIOTLinkConfig == null){
                    wxPayApiIOTLinkConfig = WxPayApiConfig.builder()
                            .appId(wxPayBean2.getAppId())
                            .mchId(wxPayBean2.getMchId())
                            .partnerKey(wxPayBean2.getPartnerKey())
                            .certPath(wxPayBean2.getCertPath())
                            .domain(wxPayBean2.getDomain())
                            .build();
                }
            }
        }
        return wxPayApiIOTLinkConfig;
    }
}
