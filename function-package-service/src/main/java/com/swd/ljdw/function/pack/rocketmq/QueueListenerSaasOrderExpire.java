package com.swd.ljdw.function.pack.rocketmq;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.service.SaasPaymentService;
import com.swd.ljdw.function.pack.strategy.saas.order.common.SaasOrderCommonService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zcone
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_SAAS_ORDER_EXPIRE,
        consumerGroup = RocketMQConstant.GROUP_SAAS_ORDER_EXPIRE
)
public class QueueListenerSaasOrderExpire implements RocketMQListener<MessageExt> {

    @Autowired
    private SaasOrderService saasOrderService;

    @Autowired
    private SaasPaymentService saasPaymentService;

    @Autowired
    private SaasOrderCommonService saasOrderCommonService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        String busTradeNo = null;
        try {
            if (CharSequenceUtil.isBlank(respMsg)) {
                return;
            }
            log.info("订单过期监听开始消费，message: {}", respMsg);
            busTradeNo = respMsg;
            log.info("订单号 {} 开始做支付有效期处理", busTradeNo);
            LambdaQueryWrapper<SaasOrder> orderQuery = new LambdaQueryWrapper<>();
            orderQuery.eq(SaasOrder::getBusTradeNo, busTradeNo);
            SaasOrder saasOrder = saasOrderService.getOne(orderQuery);
            if (Objects.isNull(saasOrder)) {
                log.info("订单号 {} 不存在", busTradeNo);
                return;
            }
            if (Objects.isNull(saasOrder.getPayId())) {
                if (updateOrderCancel(saasOrder)) {
                    log.info("订单号 {} 状态改为已取消", busTradeNo);
                }
                return;
            }
            if (Objects.equals(saasOrder.getStatus(), SaasOrderConstant.OrderStatus.WAITING.getOrderStatus())) {
                // 到支付中心获取最新的支付信息 true:同步到支付状态 false：未同步到支付状态
//                Boolean payStatus = saasPaymentService.checkPayStatus(busTradeNo);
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
        } catch (Exception e) {
            log.error("订单号 {} 支付有效期处理失败，MQ消费异常", busTradeNo, e);
        }
    }

    private boolean updateOrderCancel(SaasOrder saasOrder) {
        return saasOrderCommonService.cancelOrder(saasOrder);
    }

}
