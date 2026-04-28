package com.swd.ljdw.alarm.anno;

//import cn.hutool.core.util.CharsetUtil;
//import com.alibaba.fastjson.JSON;
//import com.swd.ljdw.alarm.service.FunctionVersionChecker;
//import com.swd.ljdw.commons.pojo.TokenUser;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.aspectj.lang.JoinPoint;
//import org.aspectj.lang.annotation.Aspect;
//import org.aspectj.lang.annotation.Before;
//import org.aspectj.lang.annotation.Pointcut;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import javax.servlet.http.HttpServletRequest;
//import java.net.URLDecoder;
//import java.util.Objects;
//import java.util.Optional;
//import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
//
//@Aspect
//@Component
//@Slf4j
//public class FunctionVersionAspect {
//
//    @Autowired
//    private HttpServletRequest httpRequest;
//
//
//    @Pointcut("@annotation(com.swd.ljdw.base.core.annotation.FunctionVersionCheck)")
//    public void pointCut() {}
//
//
//    @Before("pointCut() && @annotation(arg)")
//    public void before(JoinPoint joinPoint ,FunctionVersionCheck arg) throws Throwable{
//        //获取请求的token信息
//        TokenUser user = null;
//        String uri = null;
//        try {
//            String userInfo = httpRequest.getHeader("userInfo");
//            // 请求的接口路径
//            uri = httpRequest.getRequestURI();
//            userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
//            user = Optional.ofNullable(userInfo)
//                    .map(val -> JSON.parseObject(val, TokenUser.class))
//                    .orElse(null);
//        } catch (Exception e) {
//            log.error("FunctionVersionAspect before error!!!",e);
//            throw new RuntimeException("登录异常，请重新登录");
//        }
//        if (Objects.isNull(user)|| StringUtils.isBlank(uri)){
//            log.error("FunctionVersionAspect before user:{},uri:{}", user, uri);
//            throw new RuntimeException("登录异常，请重新登录");
//        }
//        log.info("FunctionVersionAspect before uri:{}, user:{}", uri, JSON.toJSONString(user));
//        FunctionVersionChecker functionVersionChecker = FunctionVersionChecker.checkers.get(uri);
//        functionVersionChecker.check(joinPoint, user, arg, uri);
//    }
//
//
//}
