package com.swd.ljdw.function.pack.elasticjob;

import cn.hutool.core.collection.CollectionUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.function.pack.constant.IsShipConstant;
import com.swd.ljdw.function.pack.service.IOrderRelateService;
import com.swd.ljdw.function.pack.service.IClientServiceProviderOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author yanzu
 * @description 更新服务商发货状态
 * @create 2023-09-08 10:39
 **/
//@Slf4j
//@Component
//@CustomJob(cron = "0 0/5 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class UpdateShipStatusJob extends BaseSimpleJob {
//
//    @Autowired
//    private IClientServiceProviderOrderService serviceProviderOrderService;
//
//    @Autowired
//    private IOrderRelateService orderRelateService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        updateShipStatus();
//        long end = System.currentTimeMillis();
//        log.info("更新服务商发货状态！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
//    }
//
//    private void updateShipStatus(){
//        log.info("更新服务商发货状态开始==================");
//        //获取所有发货中的订单
//        List<Long> orderIds = serviceProviderOrderService.queryShippingOrder();
//        List<Long> finishShipOrderIds = new ArrayList<>();
//        for (Long orderId : orderIds) {
//            Long count = orderRelateService.selectNoShipOrder(orderId);
//            if (Objects.isNull(count) || count.compareTo(0L) == 0){
//                finishShipOrderIds.add(orderId);
//            }
//        }
//        if (CollectionUtil.isNotEmpty(finishShipOrderIds)){
//            serviceProviderOrderService.batchUpdateOrderShipStatus(finishShipOrderIds, IsShipConstant.YES_SHIP);
//        }
//        log.info("更新服务商发货状态结束==================");
//    }
//}
