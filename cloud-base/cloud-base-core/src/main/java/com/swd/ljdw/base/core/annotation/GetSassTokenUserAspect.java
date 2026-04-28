package com.swd.ljdw.base.core.annotation;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.ToClientUser;
import com.swd.ljdw.commons.pojo.TokenUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.net.URLDecoder;
import java.util.Objects;
import java.util.Optional;

@Aspect
@Component
@Slf4j
public class GetSassTokenUserAspect {

    @Autowired
    private HttpServletRequest httpRequest;

    @Pointcut("execution(* com.swd.ljdw.location.controller..*(..))")
    public void locationCut() { }

    @Pointcut("execution(* com.swd.ljdw.device.controller..*(..))")
    public void deviceCut() {}

    @Pointcut("execution(* com.swd.ljdw.alarm.controller..*(..))")
    public void alarmCut() {}

    @Pointcut("execution(* com.swd.ljdw.user.controller..*(..))")
    public void userCut() {}

    @Pointcut("execution(* com.swd.ljdw.general.controller..*(..))")
    public void generalCut() {}

    @Pointcut("execution(* com.swd.ljdw.function.pack.controller..*(..))")
    public void functionCut() {}

    @Pointcut("execution(* com.swd.ljdw.multimedia.controller..*(..))")
    public void multimediaCut() {}

    @Around("locationCut() || deviceCut() || alarmCut() || userCut() || generalCut() || functionCut() || multimediaCut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable{
        GetSassTokenUser getSassTokenUser = getGetSassTokenUser(joinPoint);
        // 没有这个注解的参数直接跳过
        if (Objects.isNull(getSassTokenUser)){
            return joinPoint.proceed();
        }
        //获取请求的token信息
        String userInfo = httpRequest.getHeader("userInfo");
        try {
            userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
        } catch (UnsupportedEncodingException e) {
            log.error("getSassTokenUser error!!!",e);
        }
        if (getSassTokenUser.required() && StringUtils.isBlank(userInfo)){
            throw new RuntimeException("登录异常，请重新登录");
        }
        if (ToClientUser.class.equals(getSassTokenUser.calssType())){
            ToClientUser toClientUser = Optional.ofNullable(userInfo)
                    .map(val -> JSON.parseObject(val, ToClientUser.class))
                    .filter(val -> UserConstant.ACCOUNT_CLIENT_USER.equals(val.getUserType())
                            || UserConstant.ACCOUNT_CAR.equals(val.getUserType()))
                    .orElse(null);
            if (Objects.isNull(toClientUser) && getSassTokenUser.required()){
                throw new RuntimeException("登录异常，请重新登录");
            }
            Object[] args = joinPoint.getArgs();
            for (int i = 0; i < args.length; i++) {
                if (args[i] instanceof ToClientUser){
                    args[i] = toClientUser;
                    break;
                }
            }
            return joinPoint.proceed(args);
        } else {
            TokenUser user = Optional.ofNullable(userInfo)
                    .map(val -> JSON.parseObject(val, TokenUser.class))
                    .orElse(null);

            if (Objects.isNull(user) && getSassTokenUser.required()){
                throw new RuntimeException("登录异常，请重新登录");
            }
            Object[] args = joinPoint.getArgs();
            for (int i = 0; i < args.length; i++) {
                if (args[i] instanceof TokenUser){
                    args[i] = user;
                    break;
                }
            }
            return joinPoint.proceed(args);
        }
    }

    /**
     * 是否存在注解，如果存在就获取
     */
    private GetSassTokenUser getGetSassTokenUser(JoinPoint joinPoint) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        Parameter[] parameters = method.getParameters();
        if (parameters.length == 0){
            return null;
        }
        for (Parameter parameter : parameters) {
            // 检查每个参数上是否有GetSassTokenUser注解
            GetSassTokenUser annotation = parameter.getAnnotation(GetSassTokenUser.class);
            if (annotation != null) {
                // 如果找到了注解，返回它
                return annotation;
            }
        }
        return null;
    }

}
