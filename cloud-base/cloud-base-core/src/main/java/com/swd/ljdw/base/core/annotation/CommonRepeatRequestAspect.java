package com.swd.ljdw.base.core.annotation;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * 重复请求校验切面类
 * <br/>
 * 通过环绕通知实现基于分布式锁的重复请求拦截功能。<br/>
 * 核心逻辑：<br/>
 * 根据请求特征生成唯一请求标识<br/>
 * 使用Redisson分布式锁进行请求排他控制<br/>
 * 通过HTTP方法+URL+参数+用户信息生成{@link  CommonRepeatRequestAspect#HASH_ALGORITHM}指定类型的摘要作为锁标识<br/>
 *
 * @author LSY
 * @since 2025/4/8
 */
@Slf4j
@Aspect
@Component
public class CommonRepeatRequestAspect {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private HttpServletRequest httpRequest;

    private static final String HASH_ALGORITHM = "SHA-256";

    private static final String USER_INFO_HEADER = "userInfo";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    static {
        // 禁用null值序列化
        OBJECT_MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        // 启用属性字母排序（同时影响普通对象和Map条目）
        OBJECT_MAPPER.enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY);
        OBJECT_MAPPER.enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);
    }

    @Around("execution(* com.swd.ljdw.*.controller..*.*(..)) && " +
            "@annotation(com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker) && " +
            "(@annotation(org.springframework.web.bind.annotation.RequestMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.DeleteMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PatchMapping))")
    public Object commonRepeatRequestHandle(ProceedingJoinPoint joinPoint) throws Throwable {
        String requestId = getRequestId(joinPoint);
        RLock lock = redissonClient.getLock(RedisConstant.COMMON_REPEAT_REQUEST_LOCK + requestId);
        if (!lock.tryLock()) {
            throw new BaseException(DetailedErrorType.REPEAT_REQUEST);
        }
        try {
            return joinPoint.proceed();
        } finally {
            lock.unlock();
        }
    }

    private String getRequestId(ProceedingJoinPoint joinPoint) throws JsonProcessingException {
        String httpMethod = httpRequest.getMethod();
        String url = httpRequest.getRequestURI();
        String paramStr = getParamStr(joinPoint.getArgs());
        String userInfo = httpRequest.getHeader(USER_INFO_HEADER);
        String join = String.join(" - ", httpMethod, url, paramStr, userInfo);
        log.debug("重复请求校验requestId原始值: {}", join);
        return generateDigest(join);
    }

    private String getParamStr(Object[] args) throws JsonProcessingException {
        args = Arrays.stream(args)
                .filter(arg -> !(arg instanceof ServletResponse) && !(arg instanceof ServletRequest))
                .toArray();
        return OBJECT_MAPPER.writeValueAsString(args);
    }

    private String generateDigest(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hashBytes = md.digest(input.getBytes());
            return Hex.encodeHexString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("不支持的算法: " + HASH_ALGORITHM, e);
        }
    }
}
