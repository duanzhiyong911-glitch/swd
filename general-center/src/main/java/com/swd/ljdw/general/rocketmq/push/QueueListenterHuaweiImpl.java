package com.swd.ljdw.general.rocketmq.push;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.general.service.mq.remote.huawei.callback.dto.HuaweiCallbackPushMessageDTO;
import com.swd.ljdw.general.service.mq.remote.huawei.callback.service.IHuaweiCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RocketMQMessageListener(topic = MqConstant.TOPIC_APP_PUSH_HUAWEI_ROUTING_KEY, consumerGroup = MqConstant.GROUP_APP_PUSH_HUAWEI_ROUTING_KEY)
public class QueueListenterHuaweiImpl implements RocketMQListener<String> {
    @Autowired
    private IHuaweiCallbackService iHuaweiCallbackService;

    @Override
    public void onMessage(String respMsg) {
        try {
            log.info(">>>>>>>>>>收到华为推送转发来的消息：" + respMsg);
            HuaweiCallbackPushMessageDTO message = JSONObject.parseObject(respMsg, HuaweiCallbackPushMessageDTO.class);
            iHuaweiCallbackService.dealCallback(message);
        } catch (Exception e) {
            log.error(">>>>>>>>>>>>>华为推送转发消息MQ消费异常：{}", e.getMessage(), e);
        }
    }
}
