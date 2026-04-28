package com.swd.ljdw.general.rocketmq.push;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.general.constant.RocketConsumerGroupConstant;
import com.swd.ljdw.general.constant.RocketTopicConstant;
import com.swd.ljdw.general.entity.dto.mq.AppPushMsgDto;
import com.swd.ljdw.general.service.PushService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2023/10/31
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketTopicConstant.TOPIC_APP_PUSH_MSG, consumerGroup = RocketConsumerGroupConstant.GROUP_APP_PUSH_MSG)
public class QueueListenerAppPushMsg implements RocketMQListener<String> {
    @Autowired
    private PushService pushService;

    @Override
    public void onMessage(String message) {
        log.info("收到APP推送消息={}", message);
        try {
            pushService.handlePush(JSON.parseObject(message, AppPushMsgDto.class));
        } catch (Exception ex) {
            log.error("APP推送失败", ex);
            throw ex;
        }
    }
}
