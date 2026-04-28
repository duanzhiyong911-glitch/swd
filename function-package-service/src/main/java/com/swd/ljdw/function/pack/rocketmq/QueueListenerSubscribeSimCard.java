package com.swd.ljdw.function.pack.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.service.ClientOrderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * @Description 国际版-订阅国际卡C套餐
 * @Author ZCone
 * @Since 2023/7/24 14:11
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_SUBSCRIBE_SIM_CARD,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_SUBSCRIBE_SIM_CARD
)
public class QueueListenerSubscribeSimCard implements RocketMQListener<MessageExt> {

    @Autowired
    private ClientOrderService clientOrderService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        try {
            log.info("subscribe_sim_card接收到消息:{}", respMsg);
            ClientOrder clientOrder = JSON.parseObject(respMsg, ClientOrder.class);
            clientOrderService.handleSubscribeSimCard(clientOrder);
        } catch (Exception e) {
            log.error("监听subscribe_sim_card消息，MQ消费异常", e);
        }
    }

}
