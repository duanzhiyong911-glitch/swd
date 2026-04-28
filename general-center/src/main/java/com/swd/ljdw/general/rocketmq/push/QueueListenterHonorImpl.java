package com.swd.ljdw.general.rocketmq.push;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.general.service.mq.remote.honor.callback.dto.HonorCallbackPushMessageDTO;
import com.swd.ljdw.general.service.mq.remote.honor.callback.service.IHonorCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
@RocketMQMessageListener(topic = MqConstant.TOPIC_APP_PUSH_HONOR_ROUTING_KEY, consumerGroup = MqConstant.GROUP_APP_PUSH_HONOR_ROUTING_KEY)
@Slf4j
public class QueueListenterHonorImpl implements RocketMQListener<String> {
    @Autowired
    private IHonorCallbackService iHonorCallbackService;

    @Override
    public void onMessage(String respMsg) {
        try {
            log.info(">>>>>>>>>>收到荣耀推送转发来的消息：" + respMsg);
            HonorCallbackPushMessageDTO message = JSONObject.parseObject(respMsg, HonorCallbackPushMessageDTO.class);
            iHonorCallbackService.dealCallback(message);
        } catch (Exception e) {
            log.error(">>>>>>>>>>>>>荣耀推送转发消息MQ消费异常：{}", e.getMessage(), e);
        }
    }
}
