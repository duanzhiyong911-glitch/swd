package com.swd.ljdw.user.elasticjob;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.user.constant.ReliableDeliveryMqConstant;
import com.swd.ljdw.user.entity.po.SaasProfitSharingDetail;
import com.swd.ljdw.user.entity.pojo.profit.ReliableDeliveryMq;
import com.swd.ljdw.user.service.ReliableDeliveryMqService;
import com.swd.ljdw.user.service.SaasProfitSharingDetailService;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.util.RedissonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

//2025年2月6日15:41:08，目前没有线上支付分账，停掉

/**
 * @author zcone
 * @description saas-订单分账冻结发送MQ重试
 */
//@Slf4j
//@Component
//@CustomJob(cron = "0 0 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class SaasOrderProfitFreezeRetryJob extends BaseSimpleJob {
//
//    @Autowired
//    private ReliableDeliveryMqService reliableDeliveryMqService;
//    @Autowired
//    private SaasProfitSharingDetailService saasProfitSharingDetailService;
//    @Autowired
//    private RedissonUtils redissonUtils;
//    @Autowired
//    private MQProducer mqProducer;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        orderProfitFreezeRetry();
//        long end = System.currentTimeMillis();
//        log.info("saas-订单分账冻结发送MQ重试！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
//    }
//
//    private void orderProfitFreezeRetry() {
//        try {
//            Boolean lockFlag = redissonUtils.tryLockWithDog(RedisConstant.SAAS_ORDER_PROFIT_FREEZE_RETRY_LOCK);
//            if (!lockFlag) {
//                return;
//            }
//            log.info("saas-分账冻结补偿投递开始==================");
//            List<ReliableDeliveryMq> saasProfitFreezeList = reliableDeliveryMqService.getList(ReliableDeliveryMqConstant.BUSINESS_TYPE_SAAS_PROFIT_FREEZE, ReliableDeliveryMqConstant.SEND_FAIL);
//            if (CollectionUtil.isNotEmpty(saasProfitFreezeList)) {
//                for (ReliableDeliveryMq saasProfitFreeze : saasProfitFreezeList) {
//                    String uniqueIdentification = saasProfitFreeze.getUniqueIdentification();
//                    if (StrUtil.isEmpty(uniqueIdentification)) {
//                        return;
//                    }
//                    Long id = Long.valueOf(uniqueIdentification);
//                    LambdaQueryWrapper<SaasProfitSharingDetail> profitSharingDetailQuery = Wrappers.lambdaQuery(SaasProfitSharingDetail.class)
//                            .eq(SaasProfitSharingDetail::getId, id);
//                    SaasProfitSharingDetail profitSharingDetail = saasProfitSharingDetailService.getOne(profitSharingDetailQuery);
//                    if (Objects.isNull(profitSharingDetail)) {
//                        continue;
//                    }
//                    mqProducer.sendDelayAny(RocketMQConstant.TOPIC_SAAS_ORDER_PROFIT_FREEZE, JSONObject.toJSONString(id), 604800);
//                    LambdaUpdateWrapper<ReliableDeliveryMq> mqUpdate = Wrappers.lambdaUpdate(ReliableDeliveryMq.class)
//                            .set(ReliableDeliveryMq::getSendStatus, ReliableDeliveryMqConstant.SEND_SUCCESS)
//                            .eq(ReliableDeliveryMq::getId, id);
//                    reliableDeliveryMqService.update(mqUpdate);
//                    log.info("saas-分账冻结补偿投递成功，分账详单id为 {} ", id);
//                }
//            }
//        } finally {
//            redissonUtils.unlock(RedisConstant.SAAS_ORDER_PROFIT_FREEZE_RETRY_LOCK);
//        }
//    }
//
//}
