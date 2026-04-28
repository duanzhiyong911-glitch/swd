//package com.swd.ljdw.gateway.constant;
//
//import lombok.Data;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.cloud.context.config.annotation.RefreshScope;
//import org.springframework.stereotype.Component;
//import org.springframework.util.CollectionUtils;
//
//import java.util.Map;
//
///**
// * @author LSY
// * @since 2023/12/15
// */
//@Data
//@Component
//@RefreshScope
//public class FunctionUrlProperties {
//    @Value("#{${function.url}}")
//    private Map<String, String> functionUrlMap;
//
//    public String getFuncCode(String url) {
//        Map<String, String> tempMap = getFunctionUrlMap();
//        if (CollectionUtils.isEmpty(tempMap)) {
//            return null;
//        }
//        return tempMap.get(url);
//    }
//}
