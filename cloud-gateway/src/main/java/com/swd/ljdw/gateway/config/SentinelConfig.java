//package com.swd.ljdw.gateway.config;
//
//import com.alibaba.csp.sentinel.datasource.ReadableDataSource;
//import com.alibaba.csp.sentinel.datasource.nacos.NacosDataSource;
//import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
//import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
//import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRule;
//import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRuleManager;
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.TypeReference;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Configuration;
//
//import javax.annotation.PostConstruct;
//import java.util.List;
//
///**
// * Sentinel配置类，用于从Nacos动态加载限流规则
// */
//@Slf4j
//@Configuration
//public class SentinelConfig {
//
//    @Value("${spring.cloud.nacos.config.server-addr}")
//    private String serverAddr;
//
//    @Value("${spring.cloud.nacos.config.namespace}")
//    private String namespace;
//
//    /**
//     * 初始化用户总体限流规则数据源
//     */
//    @PostConstruct
//    public void initUserTotalFlowRules() {
//        try {
//            ReadableDataSource<String, List<FlowRule>> userTotalRuleDataSource =
//                new NacosDataSource<>(
//                    serverAddr,
//                    namespace,
//                    "SENTINEL_GROUP",
//                    "user-total-flow-rules.json",
//                    source -> JSON.parseObject(source, new TypeReference<List<FlowRule>>() {})
//                );
//            FlowRuleManager.register2Property(userTotalRuleDataSource.getProperty());
//            log.info("用户总体限流规则数据源初始化成功");
//        } catch (Exception e) {
//            log.error("用户总体限流规则数据源初始化失败", e);
//        }
//    }
//
//    /**
//     * 初始化用户接口限流规则数据源
//     */
//    @PostConstruct
//    public void initUserInterfaceFlowRules() {
//        try {
//            ReadableDataSource<String, List<ParamFlowRule>> userInterfaceRuleDataSource =
//                new NacosDataSource<>(
//                    serverAddr,
//                    namespace,
//                    "SENTINEL_GROUP",
//                    "user-interface-param-flow-rules.json",
//                    source -> JSON.parseObject(source, new TypeReference<List<ParamFlowRule>>() {})
//                );
//            ParamFlowRuleManager.register2Property(userInterfaceRuleDataSource.getProperty());
//            log.info("用户接口限流规则数据源初始化成功");
//        } catch (Exception e) {
//            log.error("用户接口限流规则数据源初始化失败", e);
//        }
//    }
//}