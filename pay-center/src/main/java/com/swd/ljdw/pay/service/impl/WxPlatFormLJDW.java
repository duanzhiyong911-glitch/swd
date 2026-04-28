package com.swd.ljdw.pay.service.impl;


import com.swd.ljdw.pay.config.wxPayConfig.WxPayApiConfig;
import com.swd.ljdw.pay.entity.po.WxPayLJDWBean;
import com.swd.ljdw.pay.service.WxPlatFormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class WxPlatFormLJDW implements WxPlatFormService {

    @Autowired
    WxPayLJDWBean wxPayLJDWBean;

    private static WxPayApiConfig wxPayApiLJDWConfig;

    @Override
    public WxPayApiConfig createConfig() {
        if (wxPayApiLJDWConfig == null){
            synchronized (this){
                if (wxPayApiLJDWConfig == null){
                    wxPayApiLJDWConfig = WxPayApiConfig.builder()
                            .appId(wxPayLJDWBean.getAppId())
                            .mchId(wxPayLJDWBean.getMchId())
                            .partnerKey(wxPayLJDWBean.getPartnerKey())
                            .certPath(wxPayLJDWBean.getCertPath())
                            .domain(wxPayLJDWBean.getDomain())
                            .build();
                }
            }
        }
        return wxPayApiLJDWConfig;
    }
}
