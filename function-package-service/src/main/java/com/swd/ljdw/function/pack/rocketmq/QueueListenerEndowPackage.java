package com.swd.ljdw.function.pack.rocketmq;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.function.pack.service.ClientPayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * @ClassName QueueListenerEndowPackage
 * @Author wuyz
 * @Date 2023/5/16 21:11
 **/
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_ENDOW_PACKAGE,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_ENDOW_PACKAGE
)
public class QueueListenerEndowPackage implements RocketMQListener<MessageExt> {

    @Autowired
    private ClientPayService clientPayService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        try {
            if (CharSequenceUtil.isBlank(respMsg)) {
                return;
            }
            log.info("套餐赋予监听开始消费，message: {}", respMsg);
            String busTradeNo = null;
            try {
                busTradeNo = JSON.parseObject(respMsg, String.class);
                clientPayService.ship(busTradeNo);
            } catch (Exception e) {
                log.info("订单号 {} 发货失败，MQ消费异常", busTradeNo);
                log.error("订单号 {} 发货失败，MQ消费异常 {}", busTradeNo, e);
                //添加补发货标识
                clientPayService.updateReShip(busTradeNo);
            }
        } catch (Exception e) {
            log.error("数据{}，MQ消费异常{}", respMsg, e);
        }

    }
}
