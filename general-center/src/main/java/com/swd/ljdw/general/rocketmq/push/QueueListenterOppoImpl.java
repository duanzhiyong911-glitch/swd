package com.swd.ljdw.general.rocketmq.push;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.general.service.mq.remote.oppo.callback.dto.OppoCallbackPushMessageDTO;
import com.swd.ljdw.general.service.mq.remote.oppo.callback.service.IOppoCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RocketMQMessageListener(topic = MqConstant.TOPIC_APP_PUSH_OPPO_ROUTING_KEY, consumerGroup = MqConstant.GROUP_APP_PUSH_OPPO_ROUTING_KEY)
public class QueueListenterOppoImpl implements RocketMQListener<String> {
    @Autowired
    private IOppoCallbackService iOppoCallbackService;

    @Override
    public void onMessage(String respMsg) {
        try {
            log.info(">>>>>>>>>>收到OPPO推送转发来的消息：" + respMsg);
            List<OppoCallbackPushMessageDTO> messages = JSONObject.parseObject(respMsg, new TypeReference<List<OppoCallbackPushMessageDTO>>() {
            });
            iOppoCallbackService.dealCallback(messages);
        } catch (Exception e) {
            log.error(">>>>>>>>>>>>>OPPO推送转发消息MQ消费异常：{}", e.getMessage(), e);
        }
    }
}
