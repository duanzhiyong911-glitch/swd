package com.swd.ljdw.function.pack.elasticjob;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.service.SaasPaymentService;
import com.swd.ljdw.function.pack.strategy.saas.order.common.SaasOrderCommonService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * @author 20438
 */
@Component
@CustomJob(cron="0/1 * * * * ?", jobStrategy = JobStrategy.SIMPLE)
@Slf4j
public class CancelExpiredOrderJob extends BaseSimpleJob {

    @Autowired
    private SaasOrderService saasOrderService;

    @Autowired
    private SaasPaymentService saasPaymentService;

    @Autowired
    private SaasOrderCommonService saasOrderCommonService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        log.info("定时取消预订单任务开始执行");
        long start = System.currentTimeMillis();
        LambdaQueryWrapper<SaasOrder> orderQuery = new LambdaQueryWrapper<>();
        orderQuery.le(SaasOrder::getCreateTime, new Date(DateTimeUtil.getUTCTimestamp() - SaasOrderConstant.DEFAULT_ORDER_DELAY * 1000L));
        orderQuery.eq(SaasOrder::getStatus, SaasOrderConstant.OrderStatus.WAITING.getOrderStatus());
        List<SaasOrder> expiredOrders = saasOrderService.list(orderQuery);
        if (CollectionUtils.isEmpty(expiredOrders)) {
            return;
        }

        // 取消过期订单
        for (SaasOrder saasOrder : expiredOrders) {
            String busTradeNo = saasOrder.getBusTradeNo();
            if (Objects.isNull(saasOrder.getPayId())) {
                if (updateOrderCancel(saasOrder)) {
                    log.info("订单号 {} 状态改为已取消", busTradeNo);
                }
                return;
            }
            if (Objects.equals(saasOrder.getStatus(), SaasOrderConstant.OrderStatus.WAITING.getOrderStatus())) {
                // 获取订单最新支付状态
                Integer status = saasPaymentService.getPayStatus(busTradeNo);
                if (PayStatusConstant.PAY_YES.equals(status)) {
                    // 进行异步发货
                    saasPaymentService.asyncShip(busTradeNo);
                } else {
                    if (updateOrderCancel(saasOrder)) {
                        log.info("订单号 {} 状态改为已取消", busTradeNo);
                    }
                }
            }
        }
        long end = System.currentTimeMillis();
        log.info("定时取消预订单任务执行结束,总耗时:{}ms", end - start);
    }

    private boolean updateOrderCancel(SaasOrder saasOrder) {
        return saasOrderCommonService.cancelOrder(saasOrder);
    }
}
