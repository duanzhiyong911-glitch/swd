package com.swd.ljdw.function.pack.rocketmq;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.OrderStatusConstant;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.service.ClientOrderService;
import com.swd.ljdw.function.pack.service.ClientPayService;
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
 * @ClassName QueueListenterOrderExpire
 * @Author wuyz
 * @Date 2022/11/29 11:43
 **/
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_DELAY_ORDER_EXPIRE,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_DELAY_ORDER_EXPIRE
)
public class QueueListenerOrderExpire implements RocketMQListener<MessageExt> {

    @Autowired
    private ClientOrderService clientOrderService;

    @Autowired
    private ClientPayService clientPayService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        String busTradeNo = null;
        Date date = DateTimeUtil.getUTCDate();
        try {
            if (CharSequenceUtil.isBlank(respMsg)) {
                return;
            }
            log.info("订单过期监听开始消费，message: {}", respMsg);
            busTradeNo = JSON.parseObject(respMsg, String.class);
            log.info("订单号 {} 开始做支付有效期处理", busTradeNo);
            ClientOrder clientOrder = clientOrderService.selectByBusTradeNo(busTradeNo);
            if (clientOrder != null) {
                if (Objects.nonNull(clientOrder.getPayId())) {
                    if (OrderStatusConstant.NOT_PAY.compareTo(clientOrder.getStatus()) == 0) {
                        //到paycenter获取最新的支付信息 true:同步到支付状态 false：未同步到支付状态
                        Boolean payStatus = clientPayService.checkPayStatus(busTradeNo);
                        //获取订单最新支付状态
                        Integer status = clientPayService.getPayStatus(busTradeNo);
                        if (payStatus && PayStatusConstant.PAY_YES.equals(status)) {
                            //进行异步发货
                            clientPayService.orderShip(busTradeNo);
                        } else {
                            ClientOrder update = new ClientOrder();
                            update.setStatus(OrderStatusConstant.CANCEL_PAY);
                            update.setUpdateTime(date);
                            update.setOrderId(clientOrder.getOrderId());
                            clientOrderService.update(update);
                            log.info("订单号 {} 状态改为已取消", busTradeNo);
                        }
                    }
                } else {
                    ClientOrder update = new ClientOrder();
                    update.setStatus(OrderStatusConstant.CANCEL_PAY);
                    update.setUpdateTime(date);
                    update.setOrderId(clientOrder.getOrderId());
                    clientOrderService.update(update);
                    log.info("订单号 {} 状态改为已取消", busTradeNo);
                }
            } else {
                log.info("订单号 {} 不存在", busTradeNo);
            }
            log.info("订单号 {} 结束做支付有效期处理", busTradeNo);

        } catch (Exception e) {
            log.info("订单号 {} 支付有效期处理失败，MQ消费异常", busTradeNo);
            log.error("C端APP订单支付有效期，MQ消费异常", e);
        }
    }
}
