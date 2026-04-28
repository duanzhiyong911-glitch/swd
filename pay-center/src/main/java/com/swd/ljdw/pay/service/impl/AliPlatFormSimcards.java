//package com.swd.ljdw.pay.service.impl;
//
//import com.swd.ljdw.pay.config.aliPayConfig.AliPayApiConfig;
//import com.swd.ljdw.pay.config.aliPayConfig.AliPayApiConfigKit;
//import com.swd.ljdw.pay.entity.po.AliPayBean;
//import com.swd.ljdw.pay.service.AliPlatFormService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.Optional;
//
///**
// * @author zcone
// */
//@Service
//public class AliPlatFormSimcards implements AliPlatFormService {
//
//    @Autowired
//    AliPayBean aliPayBean;
//
//    private static AliPayApiConfig aliPayApiSimCardsConfig;
//
//    public static void init(AliPayBean aliPayBean) {
//        aliPayApiSimCardsConfig = AliPayApiConfig.builder()
//                    .setAppId(aliPayBean.getAppId())
//                    .setPrivateKey(aliPayBean.getPrivateKey())
//                    .setAliPayPublicKey(aliPayBean.getPublicKey())
//                    .setServiceUrl(aliPayBean.getServerUrl())
//                    .setDomain(aliPayBean.getDomain())
//                    .setCharset("UTF-8")
//                    .setSignType("RSA2")
//                    // 普通公钥方式
//                    .build();
//        AliPayApiConfigKit.putApiConfig(aliPayApiSimCardsConfig);
//    }
//
//    @Override
//    public AliPayApiConfig createConfig() {
//        return Optional.ofNullable(aliPayApiSimCardsConfig)
//                    .orElse(initConfig());
//    }
//
//    private AliPayApiConfig initConfig() {
//        if (aliPayApiSimCardsConfig == null) {
//            synchronized (this) {
//                if (aliPayApiSimCardsConfig == null) {
//                    aliPayApiSimCardsConfig = AliPayApiConfig.builder()
//                            .setAppId(aliPayBean.getAppId())
//                            .setPrivateKey(aliPayBean.getPrivateKey())
//                            .setAliPayPublicKey(aliPayBean.getPublicKey())
//                            .setServiceUrl(aliPayBean.getServerUrl())
//                            .setDomain(aliPayBean.getDomain())
//                            .setCharset("UTF-8")
//                            // 普通公钥方式
//                            .setSignType("RSA2")
//                            .build();
//                }
//            }
//        }
//        return AliPayApiConfigKit.putApiConfig(aliPayApiSimCardsConfig);
//    }
//
//}
