//package com.swd.ljdw.base.core.annotation;
//
//import cn.hutool.core.util.CharsetUtil;
//import com.alibaba.csp.sentinel.Entry;
//import com.alibaba.csp.sentinel.SphU;
//import com.alibaba.csp.sentinel.slots.block.BlockException;
//import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
//import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
//import com.alibaba.fastjson.JSON;
//import com.swd.ljdw.base.core.exception.BaseException;
//import com.swd.ljdw.base.core.util.UserContextHolder;
//import com.swd.ljdw.commons.enums.DetailedErrorType;
//import com.swd.ljdw.commons.enums.ErrorTranslateCode;
//import com.swd.ljdw.commons.pojo.TokenUser;
//import com.swd.ljdw.commons.util.JwtUtil;
//import io.jsonwebtoken.Claims;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.compress.utils.Lists;
//import org.apache.commons.lang3.StringUtils;
//import org.aspectj.lang.ProceedingJoinPoint;
//import org.aspectj.lang.annotation.Around;
//import org.aspectj.lang.annotation.Aspect;
//import org.aspectj.lang.annotation.Pointcut;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.servlet.http.HttpServletRequest;
//import java.io.UnsupportedEncodingException;
//import java.net.URLDecoder;
//import java.util.*;
//
//@Aspect
//@Component
//@Slf4j
//public class RateLimitAspect {
//
//    @Autowired
//    private HttpServletRequest httpRequest;
//
//    private static final String USER_INTERFACE_RESOURCE_PREFIX = "user_interface_";
//    private static final String USER_TOTAL_RESOURCE_PREFIX = "user_total_";
//    private static final String USER_TOTAL_RESOURCE_DEFAULT = "user_total_default";
//
//    @Pointcut("execution(* com.swd.ljdw.location.controller..*(..))")
//    public void locationCut() { }
//
//    @Pointcut("execution(* com.swd.ljdw.device.controller..*(..))")
//    public void deviceCut() {}
//
//    @Pointcut("execution(* com.swd.ljdw.alarm.controller..*(..))")
//    public void alarmCut() {}
//
//    @Pointcut("execution(* com.swd.ljdw.user.controller..*(..))")
//    public void userCut() {}
//
//    @Pointcut("execution(* com.swd.ljdw.general.controller..*(..))")
//    public void generalCut() {}
//
//    @Pointcut("execution(* com.swd.ljdw.function.pack.controller..*(..))")
//    public void functionCut() {}
//
//    @Pointcut("execution(* com.swd.ljdw.multimedia.controller..*(..))")
//    public void multimediaCut() {}
//
//    @Around("locationCut() || deviceCut() || alarmCut() || userCut() || generalCut() || functionCut() || multimediaCut()")
//    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
//        //获取请求的token信息
//
//        String jwt = httpRequest.getHeader("token");
//        log.info("触发限流规则，jwt: {}", jwt);
//        TokenUser user = null;
//        //        String userInfo = httpRequest.getHeader("userInfo");
//        // 没有token直接跳过
//        if (StringUtils.isBlank(jwt)){
//            return joinPoint.proceed();
//        }
//        try {
//            Claims claims = JwtUtil.parseJWT(jwt);
//            String userInfo = claims.getSubject();
//            user = UserContextHolder.parseTokenUserFromUserInfo(userInfo);
////            userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
//        } catch (UnsupportedEncodingException e) {
//            log.error("getSassTokenUser error!!!",e);
//        }
////        TokenUser user = Optional.ofNullable(userInfo)
////                .map(val -> JSON.parseObject(val, TokenUser.class))
////                .orElse(null);
//
//        if (Objects.isNull(user)){
//            throw new RuntimeException("登录异常，请重新登录");
//        }
//        // 构造用户接口资源名 - 从 HttpServletRequest 获取路径
//        String path = httpRequest.getRequestURI();
//        // 构造用户接口资源名
//        String userInterfaceResource = USER_INTERFACE_RESOURCE_PREFIX + user.getEntId() + "_" + path;
//        // 构造用户总体资源名
//        String userTotalResource = USER_TOTAL_RESOURCE_PREFIX + user.getEntId();
//
//        // 三级限流检查
//        Entry interfaceEntry = null;
//        Entry totalEntry = null;
//        Entry defaultEntry = null;
//        List<String> limitedResources = Lists.newArrayList();
//        try {
//            // 第一级：检查并应用接口级限流规则（如果配置了的话）
//            if (existsFlowRule(userInterfaceResource, limitedResources)) {
//                interfaceEntry = SphU.entry(userInterfaceResource);
//            }
//            // 第二级：检查并应用用户级限流规则（如果配置了的话）
//            if (existsFlowRule(userTotalResource, limitedResources)) {
//                totalEntry = SphU.entry(userTotalResource);
//            } else if (existsFlowRule(USER_TOTAL_RESOURCE_DEFAULT, limitedResources)) {
//                // 第三级：检查并应用默认限流规则（如果配置了的话）
//                defaultEntry = SphU.entry(USER_TOTAL_RESOURCE_DEFAULT);
//            }
//            log.warn("请求被限流，资源名称: {}", JSON.toJSONString(limitedResources));
//            // 执行原方法
//            return joinPoint.proceed();
//        } catch (BlockException ex) {
//            throw new BaseException(ErrorTranslateCode.TOO_MANY_REQUESTS);
//        } finally {
//            // 按照进入的相反顺序退出（LIFO原则）
//            if (defaultEntry != null) {
//                defaultEntry.exit();
//            }
//            if (totalEntry != null) {
//                totalEntry.exit();
//            }
//            if (interfaceEntry != null) {
//                interfaceEntry.exit();
//            }
//        }
//    }
//
//    /**
//     * 检查是否存在指定资源的流控规则（包括普通规则和网关规则）
//     * @param resourceName 资源名称
//     * @return 是否存在规则
//     */
//    private boolean existsFlowRule(String resourceName, List<String> limitedResources) {
//        // 检查普通流控规则
//        List<FlowRule> flowRules = FlowRuleManager.getRules();
//        boolean exists = flowRules.stream().anyMatch(rule -> resourceName.equals(rule.getResource()));
//        if (exists) {
//            limitedResources.add(resourceName);
//            log.info("找到普通流控规则，资源名称: {}", resourceName);
//            return true;
//        }
//        log.warn("未找到资源 {} 的任何类型规则", resourceName);
//        return false;
//    }
//
//
//}
