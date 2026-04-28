package com.swd.ljdw.general.config.aop;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.JwtUtil;
import com.swd.ljdw.general.constant.NotAuthUrlProperties;
import com.swd.ljdw.general.util.RedisUtils;
import com.swd.ljdw.general.util.StringUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Date;

/**
 * @Description OpenApiAuthAop
 * @Author wangyi
 * @Date 2025-02-18
 */
@Aspect
@Component
@Slf4j
public class OpenApiAuthAop implements Ordered {
    @Autowired
    private HttpServletRequest request;
    
    @Autowired
    private HttpServletResponse response;
    
    @Autowired
    private NotAuthUrlProperties notAuthUrlProperties;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Resource
    private RedisUtils redisUtils;
    
    @Pointcut("execution(* com.swd.ljdw.general.controller.api..*.*(..)) || execution(* com.swd.ljdw.general.controller.openapi..*.*(..))")
    public void apiController() {}
    
    @Around("apiController()")
    public Object afterReturning(ProceedingJoinPoint joinPoint) throws Throwable {
        if (notAuthUrlProperties.getShouldSkipUrls().contains(request.getRequestURI())) {
            return joinPoint.proceed();
        }
        String token = request.getHeader("token");
        
        if (StringUtil.isBlank(token)) {
            Object[] args = joinPoint.getArgs();
            MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
            String[] parameterNames = methodSignature.getParameterNames();
            token = extractTokenFromArgs(args, parameterNames);
        }
        if (StringUtil.isBlank(token)) {
            return handleUnauthorizedResponse(ErrorTranslateCode.NO_TOKEN.getErrorDesc());
        }
        String exp = parseToken(token);
        if (StringUtil.isNotBlank(exp)) {
            return handleUnauthorizedResponse(exp);
        }
        
        // 继续执行原方法
        return joinPoint.proceed();
    }
    
    private String extractTokenFromArgs(Object[] args, String[] parameterNames) {
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            String parameterName = parameterNames[i];
            
            if (arg == null) {
                continue;
            }
            
            // 如果参数名是 "token"，且参数值为字符串，则直接视为 token
            if ("token".equals(parameterName) && arg instanceof String) {
                return (String) arg;
            }
            
            // 如果参数是一个对象，检查其字段是否有名为 "token" 的字段
            if (!isBasicType(arg.getClass())) {
                String tokenFromFields = getTokenFromFields(arg);
                if (tokenFromFields != null) {
                    return tokenFromFields;
                }
            }
        }
        return null; // 未找到 token
    }
    
    private String getTokenFromFields(Object arg) {
        Field[] fields = arg.getClass().getDeclaredFields();
        for (Field field : fields) {
            if ("token".equals(field.getName())) {
                field.setAccessible(true); // 允许访问私有字段
                try {
                    return (String) field.get(arg); // 获取 token 值
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }
        return null; // 未找到 token
    }
    
    private boolean isBasicType(Class<?> clazz) {
        return clazz.isPrimitive() ||
                clazz.equals(String.class) ||
                Number.class.isAssignableFrom(clazz) ||
                Boolean.class.equals(clazz) ||
                Character.class.equals(clazz) ||
                Enum.class.isAssignableFrom(clazz);
    }
    
    private String parseToken(String jwt) {
        try {
            Claims claims = JwtUtil.parseJWT(jwt);
            String userInfo = claims.getSubject();
            TokenUser user = UserContextHolder.parseTokenUserFromUserInfo(userInfo);
            //过期jwt，则直接返回
            if(claims.getExpiration().compareTo(new Date()) < 0
                    || isInvalidateToken(RedisConstant.SAAS_INVALIDATE_TOKEN_KEY+user.getUserId(),claims.getIssuedAt().getTime())){
                log.error("token已过期。token=[{}]", jwt);
                return ErrorTranslateCode.EXPIRE_TOKEN.getErrorDesc();
            }
            //将 jwt 中解析用户信息并设置到Header中
            request.setAttribute("userInfo", user);
        } catch (Exception e){
            log.error("jwt parse or set userInfo to attribute failed" + e);
            return ErrorTranslateCode.BAD_TOKEN.getErrorDesc();
        }
        return null;
    }
    
    /**
     * 判断token是否失效
     *
     * @param key redis key
     * @param iatTime token 签发时间
     * @return true失效
     */
    public boolean isInvalidateToken(String key,long iatTime){
        if (!redisUtils.hasKey(key)){
            return false;
        }
        Object value = redisUtils.get(key);
        if (value instanceof String) {
            try {
                long storedTime = Long.parseLong((String) value);
                // 判断是否失效：操作时间大于签发时间
                return storedTime > iatTime;
            } catch (NumberFormatException e) {
                log.warn("redis存储的失效时间格式错误，key=" + key);
                return false;
            }
        } else {
            log.warn("redis存储的失效时间格式错误，key=" + key);
            return false;
        }
    }
    
    // 返回 401 Unauthorized 响应
    private Object handleUnauthorizedResponse(String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 设置 HTTP 状态码为 401
        response.setContentType("application/json;charset=UTF-8");
        
        // 返回的 JSON 消息
        // String responseBody = objectMapper.writeValueAsString(
        //         new ErrorResponse(401, msg)
        // );
        response.getWriter().write(msg);
        return null; // 不继续执行原方法
    }
    
    // // 内部类，用于封装错误响应
    // @Data
    // public static class ErrorResponse {
    //     private int code;
    //     private String message;
    //
    //     public ErrorResponse(int code, String message) {
    //         this.message = message;
    //     }
    // }


    @Override
    public int getOrder() {
        return 100;
    }
}
