package com.swd.ljdw.pay.service.impl;

import com.swd.ljdw.pay.config.wxPayConfig.WxPayApiConfig;
import com.swd.ljdw.pay.entity.po.WxPayDWJLBean;
import com.swd.ljdw.pay.service.WxPlatFormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName WxPlatFormClient
 * @Description TODO
 * @Author wuyz
 * @Date 2023/5/5 16:50
 **/
@Service
public class WxPlatFormClientDWJL implements WxPlatFormService {

    @Autowired
    WxPayDWJLBean wxPayDWJLBean;

    private static WxPayApiConfig wxPayDWJLConfig;

    @Override
    public WxPayApiConfig createConfig() {
        if (wxPayDWJLConfig == null){
            synchronized (this){
                if (wxPayDWJLConfig == null){
                    wxPayDWJLConfig = WxPayApiConfig.builder()
                            .appId(wxPayDWJLBean.getAppId())
                            .mchId(wxPayDWJLBean.getMchId())
                            .partnerKey(wxPayDWJLBean.getPartnerKey())
                            .certPath(wxPayDWJLBean.getCertPath())
                            .domain(wxPayDWJLBean.getDomain())
                            .build();
                }
            }
        }
        return wxPayDWJLConfig;
    }
}
