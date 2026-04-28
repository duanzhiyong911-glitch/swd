package com.swd.ljdw.function.pack.elasticjob;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.OrderShipKey;
import com.swd.ljdw.function.pack.service.IClientServiceProviderOrderService;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.function.pack.service.ClientOrderService;
import com.swd.ljdw.function.pack.service.ClientPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName CompensateShipJob
 * @Author wuyz
 * @Date 2023/4/16 15:05
 **/
//@Slf4j
//@Component
//@CustomJob(cron = "0 0/5 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class CompensateShipJob extends BaseSimpleJob {
//
//    @Autowired
//    private ClientOrderService clientOrderService;
//
//    @Autowired
//    private RedisService redisService;
//
//    @Autowired
//    private ClientPayService clientPayService;
//
//    @Autowired
//    private IClientServiceProviderOrderService serviceProviderOrderService;
//
//    @Autowired
//    private RedisTemplate<String, String> redisTemplate;
//
//    public static final String LOCK_PREFIX = "compensateShip";
//
////    @Override
////    public void execute(ShardingContext shardingContext) {
////        long start = System.currentTimeMillis();
////        compensateShipJob();
////        long end = System.currentTimeMillis();
////        log.info("c端订单发货补偿！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
////    }
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        compensateShipJob();
//        long end = System.currentTimeMillis();
//        log.info("c端订单发货补偿！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
//    }
//
//    private void compensateShipJob() {
//        log.info("c端订单发货补偿开始==================");
//        String lockName = LOCK_PREFIX + "0";
//        // redis添加缓存如果不存在，避免项目多节点同时执行
//        Boolean success = redisTemplate.opsForValue()
//                .setIfAbsent(lockName, "1", 60, TimeUnit.SECONDS);
//        try {
//            if (Boolean.TRUE.equals(success)){
//                //获取需要补发货的数据
//                Date now = DateTimeUtil.getUTCDate();
//                //查询当前时间半个月前的数据
//                Date before = DateUtil.offset(now, DateField.DAY_OF_MONTH,-15);
//                List<String> busTradeNos = clientOrderService.queryCompensateOrder(now,before);
//                for (String busTradeNo : busTradeNos) {
//                    //校验订单是否是异常订单
//                    String value = redisService.get(OrderShipKey.ERROR_ORDER_KEY + busTradeNo);
//                    if (value != null && ! "".equals(value)){
//                        log.info("订单号 {} 发货存在异常，跳过此次发货",busTradeNo);
//                        continue;
//                    }
//                    clientPayService.ship(busTradeNo);
//                }
//            }else {
//                log.info("c端订单发货补偿锁定失败==================");
//            }
//        }finally {
//            if (Boolean.TRUE.equals(success)) {
//                redisTemplate.delete(lockName);
//            }
//        }
//
//        log.info("c端订单发货补偿结束==================");
//    }
//
//    @Scheduled(cron ="${scheduled.CompensateShipJob}")
//    public void job02() {
//        log.info("服务商订单发货补偿开始==================");
//        String lockName = LOCK_PREFIX + "1";
//        // redis添加缓存如果不存在，避免项目多节点同时执行
//        Boolean success = redisTemplate.opsForValue()
//                .setIfAbsent(lockName, "1", 60, TimeUnit.SECONDS);
//        try {
//            if (Boolean.TRUE.equals(success)){
//                //获取需要补发货的数据
//                List<String> busTradeNos = serviceProviderOrderService.queryCompensateOrder();
//                if (CollUtil.isNotEmpty(busTradeNos)){
//                    for (String busTradeNo : busTradeNos) {
//                        serviceProviderOrderService.ship(busTradeNo);
//                    }
//                }
//            }else {
//                log.info("服务商订单发货补偿锁定失败==================");
//            }
//        }finally {
//            if (Boolean.TRUE.equals(success)) {
//                redisTemplate.delete(lockName);
//            }
//        }
//        log.info("服务商订单发货补偿结束==================");
//    }
//}
