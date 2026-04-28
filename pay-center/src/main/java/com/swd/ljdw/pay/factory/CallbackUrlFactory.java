//package com.swd.ljdw.pay.factory;
//
//import com.swd.ljdw.pay.config.CallbackUrlConfig;
//import com.swd.ljdw.pay.constant.PlatformTypeEnum;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.PostConstruct;
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * @ClassName CallbackUrlFactory
// * @Author wuyz
// * @Date 2022/11/10 15:58
// **/
//@Component
//public class CallbackUrlFactory {
//
//    @Autowired
//    private CallbackUrlConfig callbackUrlConfig;
//
//    private Map<Integer,String> urls = new HashMap<>();
//
//    @PostConstruct
//    private void buildUrlsMap() {
////        urls.put(PlatformTypeEnum.LJDW.getPlatformType(),callbackUrlConfig.getLjdw());
////        urls.put(PlatformTypeEnum.CLIENT.getPlatformType(), callbackUrlConfig.getClient());
////        urls.put(PlatformTypeEnum.SERVICEPROVIDER.getPlatformType(), callbackUrlConfig.getServiceProvider());
////        urls.put(PlatformTypeEnum.CLIENTDWJLL.getPlatformType(),callbackUrlConfig.getClient());
//        urls.put(PlatformTypeEnum.SAAS.getPlatformType(), callbackUrlConfig.getSaas());
//    }
//
//    public String getUrl(Integer platform){
//        return urls.get(platform);
//    }
//
//}
