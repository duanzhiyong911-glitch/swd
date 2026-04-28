package com.swd.ljdw.function.pack.rocketmq;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.OrderStatusConstant;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.constant.ProviderOrderStatusConstant;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.ServiceOrdeStatusVO;
import com.swd.ljdw.function.pack.mapper.core.ClientPaymentMapper;
import com.swd.ljdw.function.pack.service.IClientServiceProviderOrderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * @ClassName QueueListenerPackageGiveawayOrderExpire
 * @Author wuyz
 * @Date 2022/11/29 11:43
 **/
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_PACKAGE_GIVEAWAY_ORDER_EXPIRE,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_PACKAGE_GIVEAWAY_ORDER_EXPIRE
)
public class QueueListenerPackageGiveawayOrderExpire implements RocketMQListener<MessageExt> {

    @Autowired
    private IClientServiceProviderOrderService serviceProviderOrderService;

    @Autowired
    private ClientPaymentMapper clientPaymentMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        String orderId = null;
        Date date = DateTimeUtil.getUTCDate();
        try {
            log.info("订单过期监听开始消费，message: {}", respMsg);
            orderId = JSON.parseObject(respMsg, String.class);
            log.info("订单号 {} 开始做支付有效期处理", orderId);
            LambdaQueryWrapper<ClientServiceProviderOrder> queryWrapper = Wrappers.lambdaQuery(ClientServiceProviderOrder.class);
            queryWrapper.eq(ClientServiceProviderOrder::getId, orderId);
            ClientServiceProviderOrder order = serviceProviderOrderService.getOne(queryWrapper);

            if (Objects.isNull(order)) {
                log.error("订单不存在,id:{}", orderId);
                return;
            }

            // 判断订单是否完成
            if (order.getStatus().equals(OrderStatusConstant.FINISH_PAY) || order.getStatus().equals(OrderStatusConstant.CANCEL_PAY)) {
                log.info("订单状态已更新id:{}", orderId);
                return;
            }
            // 如果没有支付单号更新订单状态为取消，平台余额支付的没有支付单号代表没有支付
            if (Objects.isNull(order.getPayId())) {
                updateOrderCancel(orderId, date);
            } else {
                // 如果订单状态为待支付，则去支付中心查询最新订单状态
                if (OrderStatusConstant.NOT_PAY.compareTo(order.getStatus()) == 0) {
                    ClientPayment clientPayment = clientPaymentMapper.selectByPayId(order.getPayId());
                    if (Objects.equals(clientPayment.getType(), PayTypeConstant.WX)) {
                        // 查询并更新订单状态  到paycenter获取最新的支付信息
                        ServiceOrdeStatusVO status = serviceProviderOrderService.getProviderOrderStatus(clientPayment.getOutTradeNo());
                        if (status.getPayStatus().equals(PayStatusConstant.PAY_NOT)) {
                            updateOrderCancel(orderId, date);
                        }
                    } else {
                        updateOrderCancel(orderId, date);
                    }
                }
            }
            log.info("订单号 {} 结束做支付有效期处理", orderId);
        } catch (Exception e) {
            log.info("订单号 {} 支付有效期处理失败，MQ消费异常", orderId);
            log.error("套餐赠送订单支付有效期，MQ消费异常", e);
        }
    }

    private void updateOrderCancel(String orderId, Date date) {
        // 更新服务商订单状态 订单状态;1.已完成 2.待支付 3.已取消
        LambdaUpdateWrapper<ClientServiceProviderOrder> providerOrderUpdateWrapper = Wrappers.lambdaUpdate(ClientServiceProviderOrder.class);
        providerOrderUpdateWrapper.set(ClientServiceProviderOrder::getStatus, ProviderOrderStatusConstant.CANCELED)
                .set(ClientServiceProviderOrder::getUpdateTime, date)
                .eq(ClientServiceProviderOrder::getId, orderId);
        boolean providerOrderUpdate = serviceProviderOrderService.update(null, providerOrderUpdateWrapper);
        if (providerOrderUpdate) {
            log.info("订单号 {} 状态改为已取消", orderId);
        }
    }
}
