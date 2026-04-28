package com.swd.ljdw.pay.service.impl;

import com.swd.ljdw.pay.config.wxPayConfig.WxPayApiConfig;
import com.swd.ljdw.pay.entity.po.WxPaySaasBean;
import com.swd.ljdw.pay.service.WxPlatFormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zcone
 */
@Service
public class WxPlatFormSaas implements WxPlatFormService {

    @Autowired
    WxPaySaasBean wxPaySaasBean;

    private static WxPayApiConfig wxPayApiSAASConfig;

    @Override
    public WxPayApiConfig createConfig() {
        if (wxPayApiSAASConfig == null){
            synchronized (this){
                if (wxPayApiSAASConfig == null){
                    wxPayApiSAASConfig = WxPayApiConfig.builder()
                            .appId(wxPaySaasBean.getAppId())
                            .mchId(wxPaySaasBean.getMchId())
                            .partnerKey(wxPaySaasBean.getPartnerKey())
                            .certPath(wxPaySaasBean.getCertPath())
                            .domain(wxPaySaasBean.getDomain())
                            .build();
                }
            }
        }
        return wxPayApiSAASConfig;
    }

}
