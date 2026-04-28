package com.swd.ljdw.function.pack.elasticjob;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.github.xiaoymin.knife4j.core.util.CollectionUtils;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.function.pack.entity.po.Version;
import com.swd.ljdw.function.pack.entity.po.VersionFunction;
import com.swd.ljdw.function.pack.entity.pojo.function.Function;
import com.swd.ljdw.function.pack.entity.vo.UrlsFunctionRedisCacheVo;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.function.pack.service.VersionFunctionService;
import com.swd.ljdw.function.pack.service.VersionService;
import com.swd.ljdw.function.pack.service.impl.FunctionServiceImpl;
import com.swd.ljdw.function.pack.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

//2025年2月6日15:43:59，无用，停掉

/**
 * 所有功能缓存
 * @author liduchang
 */
//@Component
//@Slf4j
//// cron = "0 0/10 * * * ?"
//@CustomJob(cron = "0 0/10 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class UrlsFunctionCacheJob extends BaseSimpleJob {
//
//    @Autowired
//    private RedisUtils redisUtils;
//    @Autowired
//    private FunctionServiceImpl functionService;
//    @Autowired
//    private VersionFunctionService versionFunctionService;
//    @Autowired
//    private RedisService redisService;
//
//    @Autowired
//    private VersionService versionService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        setUrlsFunctionRedisCache();
//        long end = System.currentTimeMillis();
//        log.info("UrlsFunctionCacheJob execute 分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
//    }
//
//    public void setUrlsFunctionRedisCache() {
//        List<Function> functionList = functionService.list();
//        if (CollectionUtils.isEmpty(functionList)){
//            return;
//        }
//        Object[] array = functionList.stream().map(fun ->
//                new UrlsFunctionRedisCacheVo(fun.getFuncId(), fun.getUrl(), fun.getRule())
//        ).toArray();
//        redisUtils.del(RedisConstant.getSassUrlsFunctionAllKey());
//        redisUtils.sSet(RedisConstant.getSassUrlsFunctionAllKey(), array);
////        LambdaQueryWrapper<Version> versionQuery = Wrappers.lambdaQuery(Version.class).eq(Version::getDeleted, 0);
////        List<Version> versionList = versionService.list(versionQuery);
////        for (Version version : versionList) {
////            LambdaQueryWrapper<VersionFunction> functionQuery = Wrappers.lambdaQuery(VersionFunction.class)
////                    .eq(VersionFunction::getDeleted, 0)
////                    .eq(VersionFunction::getVersionId, version.getVersionId());
////
////            List<VersionFunction> versionFunctionList = versionFunctionService.list(functionQuery);
////            redisService.del(RedisConstant.VERSION_FUNS_KEY + version.getVersionId());
////            List<String> funcIdListStr = versionFunctionList.stream().map(VersionFunction::getFuncId).map(String::valueOf).collect(Collectors.toList());
////            redisService.sAddPipeline(RedisConstant.VERSION_FUNS_KEY + version.getVersionId(), funcIdListStr);
////        }
//
//
//    }
//
//
//}
