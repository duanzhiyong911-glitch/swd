package com.swd.ljdw.user.elasticjob;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.user.entity.po.SaasProfitSharingDetail;
import com.swd.ljdw.user.service.SaasProfitSharingDetailService;
import com.swd.ljdw.user.util.RedissonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

//2025年2月6日15:41:08，目前没有线上支付分账，停掉

/**
 * @description  saas-订单分账解冻重试
 * @author zcone
 */
//@Slf4j
//@Component
//@CustomJob(cron = "0 0 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class SaasOrderProfitUnfreezeRetryJob extends BaseSimpleJob {
//
//    @Autowired
//    private RedissonUtils redissonUtils;
//    @Autowired
//    private SaasProfitSharingDetailService saasProfitSharingDetailService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        orderProfitUnfreezeRetry();
//        long end = System.currentTimeMillis();
//        log.info("saas-订单分账解冻重试！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
//    }
//
//    private void orderProfitUnfreezeRetry() {
//        try {
//            Boolean lockFlag = redissonUtils.tryLockWithDog(RedisConstant.SAAS_ORDER_PROFIT_UNFREEZE_RETRY_LOCK);
//            if (!lockFlag) {
//                return;
//            }
//            log.info("saas-分账解冻重试开始==================");
//            LambdaQueryWrapper<SaasProfitSharingDetail> profitSharingDetailQuery = Wrappers.lambdaQuery(SaasProfitSharingDetail.class)
//                    .eq(SaasProfitSharingDetail::getStatus, ProfitSharingConstant.ProfitStatus.FROZEN_FAIL.getStatus());
//            List<SaasProfitSharingDetail> details = saasProfitSharingDetailService.list(profitSharingDetailQuery);
//            if (CollUtil.isNotEmpty(details)) {
//                for (SaasProfitSharingDetail detail : details) {
//                    saasProfitSharingDetailService.profitFreeze(detail);
//                }
//            }
//        } finally {
//            redissonUtils.unlock(RedisConstant.SAAS_ORDER_PROFIT_UNFREEZE_RETRY_LOCK);
//        }
//    }
//
//}
