package com.swd.ljdw.location.anno;

import com.dangdang.ddframe.job.api.ShardingContext;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

//@Aspect
//@Component
//public class ElasticJobAspect {
//
//    @Pointcut("execution(* com.dangdang.ddframe.job.api.simple.SimpleJob.execute(com.dangdang.ddframe.job.api.ShardingContext))")
//    public void elasticJobPointcut() {
//    }
//
//    @Before("elasticJobPointcut()")
//    public void beforeJob(JoinPoint joinPoint) {
//        // 在任务执行前执行的逻辑
//        System.out.println("任务开始执行: ");
//    }
//
//    @AfterReturning("elasticJobPointcut()")
//    public void afterJob(JoinPoint joinPoint) {
//        // 在任务执行后执行的逻辑
//        System.out.println("任务执行完成: ");
//    }
//}