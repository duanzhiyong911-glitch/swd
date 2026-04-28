package com.swd.ljdw.user.rabbitmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.user.entity.pojo.profit.OrderProfitDTO;
import com.swd.ljdw.user.service.appToClient.ToClientPayService;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * @ClassName QueueListenerOrderProfit
 * @Description TODO
 * @Author wuyz
 * @Date 2022/11/29 11:43
 **/
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_ORDER_PROFIT,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_ORDER_PROFIT
)
public class QueueListenerOrderProfit implements RocketMQListener<MessageExt> {

    @Autowired
    private ToClientPayService payService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        String busTradeNo = null;
        try {
            if (StringUtil.isBlank(respMsg)) {
                return;
            }
            log.info("分账监听开始消费，消息内容: {}", respMsg);
            OrderProfitDTO orderProfitDTO = JSON.parseObject(respMsg, OrderProfitDTO.class);
            //进行异步分润
            payService.profit(orderProfitDTO);
            busTradeNo = orderProfitDTO.getBusTradeNo();
            log.info("订单id {} 分账处理结束！", busTradeNo);
        } catch (Exception e) {
            log.error("订单id {} 分账处理失败，MQ消费异常", busTradeNo, e);
        }
    }

}
