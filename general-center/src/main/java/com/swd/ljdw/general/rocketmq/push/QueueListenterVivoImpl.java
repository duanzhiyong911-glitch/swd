package com.swd.ljdw.general.rocketmq.push;

import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.general.service.mq.remote.vivo.callback.service.IVivoCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
@Slf4j
@RocketMQMessageListener(topic = MqConstant.TOPIC_APP_PUSH_VIVO_ROUTING_KEY, consumerGroup = MqConstant.GROUP_APP_PUSH_VIVO_ROUTING_KEY)
public class QueueListenterVivoImpl implements RocketMQListener<String> {
    @Autowired
    private IVivoCallbackService iVivoCallbackService;

    @Override
    public void onMessage(String respMsg) {
        try {
            log.info(">>>>>>>>>>收到VIVO推送转发来的消息：" + respMsg);
            iVivoCallbackService.dealCallback(respMsg);
        } catch (Exception e) {
            log.error(">>>>>>>>>>>>>VIVO推送转发消息MQ消费异常：{}", e.getMessage(), e);
        }
    }
}
