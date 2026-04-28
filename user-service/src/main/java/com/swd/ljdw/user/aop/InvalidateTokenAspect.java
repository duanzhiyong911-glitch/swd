package com.swd.ljdw.user.aop;

import com.swd.ljdw.base.core.annotation.InvalidateToken;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JwtUtil;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 *  在这个AOP中，实现了自定义的注解 {@link InvalidateToken}
 *  作用：当应用了InvalidateToken注解方法执行成功之后，使当前用户加入黑名单，在此之前的token全部失效。
 *
 * @author huangjd
 * @date 2024/7/15 14:05
 */
@Slf4j
@Component
@Aspect
public class InvalidateTokenAspect {
    @Resource
    private RedisUtils redisUtils;
    @Resource
    private EmployeeService employeeService;
    @AfterReturning(
            pointcut = "@annotation(com.swd.ljdw.base.core.annotation.InvalidateToken)",
            returning = "result"
    )
    public void afterSuccessProcess(JoinPoint joinPoint, JsonResult<?> result) {
        InvalidateToken annotation = ((MethodSignature) joinPoint.getSignature()).getMethod().getAnnotation(InvalidateToken.class);
        if (annotation != null && UserContextHolder.getCurrentUser().isPresent()){
            TokenUser user = UserContextHolder.getCurrentUser().get();
            long operateTime = System.currentTimeMillis();
            long expireTime = operateTime + JwtUtil.JWT_TTL_DATE;

            /**
             * 失效的token缓存：
             * key是：SAAS_INVALIDATE_TOKEN_KEY+userId
             * value是：当前employee操作的时间，对应数据库t_employee表的update_time或当前系统时间
             * 设置过期时间：取当前生成jwt的过期时间作为缓存的过期时间 {@link com.swd.ljdw.commons.util.JwtUtil#JWT_TTL_DATE}
             */
            Long id = null;
            try {
                if (annotation.isEnterprise()){
                    //取该次操作的企业Id
                    id = (Long)result.getData();
                    // 查询企业下的所有成员
                    List<Employee> employeeList = employeeService.getAllEmployee(id);
                    employeeList.parallelStream().forEach(employee -> {
                        String key = String.format("%s%d", RedisConstant.SAAS_INVALIDATE_TOKEN_KEY, employee.getEmployeeId());
                        redisUtils.set(key,operateTime,expireTime);
                    });
                }else if (annotation.isEmployee()){
                    //取该次操作的成员Id
                    if (result.getData() instanceof Map) {
                        Map<String, Object> map = (Map<String, Object>) result.getData();
                        id = (Long)map.get("employeeId");
                    } else {
                        id = (Long)result.getData();
                    }
                    redisUtils.set( RedisConstant.SAAS_INVALIDATE_TOKEN_KEY+id,operateTime,expireTime);
                } else if (annotation.isUser()) {
                    String key = String.valueOf(redisUtils.get(RedisConstant.SAAS_TMP_INVALIDATE_TOKEN_KEY));
                    redisUtils.set( RedisConstant.SAAS_INVALIDATE_TOKEN_KEY+key,operateTime,expireTime);
                }  else {
                    id = user.getUserId();
                    redisUtils.set( RedisConstant.SAAS_INVALIDATE_TOKEN_KEY+user.getUserId(),operateTime,expireTime);
                }
            } catch (Exception e) {
                log.error("InvalidateToken注解处理异常。应失效企业Id或用户Id是：{}，异常信息：{}",id,e.getMessage());
            }

        }
    }


}
