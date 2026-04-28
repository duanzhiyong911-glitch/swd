package com.swd.ljdw.pay.service.impl;


import com.swd.ljdw.pay.config.wxPayConfig.WxPayApiConfig;
import com.swd.ljdw.pay.entity.po.WxPayLJDWBean;
import com.swd.ljdw.pay.service.WxPlatFormService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @ClassName WxPlatFormClient
 * @Author wuyz
 * @Date 2023/5/5 16:50
 **/
public class WxPlatFormClient  implements WxPlatFormService {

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
