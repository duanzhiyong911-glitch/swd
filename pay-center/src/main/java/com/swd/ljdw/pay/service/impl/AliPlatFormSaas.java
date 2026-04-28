package com.swd.ljdw.pay.service.impl;

import com.swd.ljdw.pay.config.aliPayConfig.AliPayApiConfig;
import com.swd.ljdw.pay.config.aliPayConfig.AliPayApiConfigKit;
import com.swd.ljdw.pay.entity.po.AliPaySaasBean;
import com.swd.ljdw.pay.service.AliPlatFormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class AliPlatFormSaas implements AliPlatFormService {

    @Autowired
    AliPaySaasBean aliPaySaasBean;

    private static AliPayApiConfig aliPayApiSaasConfig;

    public static void init(AliPaySaasBean aliPaySaasBean) {
        aliPayApiSaasConfig = AliPayApiConfig.builder()
                .setAppId(aliPaySaasBean.getAppId())
                .setPrivateKey(aliPaySaasBean.getPrivateKey())
                .setAliPayPublicKey(aliPaySaasBean.getPublicKey())
                .setServiceUrl(aliPaySaasBean.getServerUrl())
                .setDomain(aliPaySaasBean.getDomain())
                .setCharset("UTF-8")
                .setSignType("RSA2")
                // 普通公钥方式
                .build();
        AliPayApiConfigKit.putApiConfig(aliPayApiSaasConfig);
    }

    @Override
    public AliPayApiConfig createConfig() {
        return Optional.ofNullable(aliPayApiSaasConfig)
                .orElse(initConfig());
    }

    private AliPayApiConfig initConfig() {
        if (aliPayApiSaasConfig == null) {
            synchronized (this) {
                if (aliPayApiSaasConfig == null) {
                    aliPayApiSaasConfig = AliPayApiConfig.builder()
                            .setAppId(aliPaySaasBean.getAppId())
                            .setPrivateKey(aliPaySaasBean.getPrivateKey())
                            .setAliPayPublicKey(aliPaySaasBean.getPublicKey())
                            .setServiceUrl(aliPaySaasBean.getServerUrl())
                            .setDomain(aliPaySaasBean.getDomain())
                            .setCharset("UTF-8")
                            .setSignType("RSA2")
                            // 普通公钥方式
                            .build();
                    AliPayApiConfigKit.putApiConfig(aliPayApiSaasConfig);
                }
            }
        }
        return AliPayApiConfigKit.putApiConfig(aliPayApiSaasConfig);
    }

}
