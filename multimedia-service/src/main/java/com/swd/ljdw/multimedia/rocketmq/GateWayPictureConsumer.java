package com.swd.ljdw.multimedia.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.multimedia.constant.MQConstant;
import com.swd.ljdw.multimedia.constant.MultimediaConstant;
import com.swd.ljdw.multimedia.constant.RocketMqConstant;
import com.swd.ljdw.multimedia.entity.dto.Multimedia;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.service.MultimediaService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RocketMQMessageListener(topic = RocketMqConstant.TOPIC_GATEWAY_PICTURE,
        selectorExpression = "*",
        consumerGroup = RocketMqConstant.GROUP_GATEWAY_PICTURE,
        consumeMode = ConsumeMode.ORDERLY)
public class GateWayPictureConsumer implements RocketMQListener<MessageExt> {

    @Autowired
    private MultimediaService multimediaService;

    @Override
    public void onMessage(MessageExt messageExt) {
        try {
            String respMsg = new String(messageExt.getBody(), "UTF-8");
            MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
            int msgId = mqMsg.getMsgId();
            log.info("多媒体队列接收，msgId:" + msgId);
            if (MQConstant.QUEUE_PICTURE_ID == msgId) {
                Multimedia multimedia = JSONObject.parseObject(mqMsg.getData().toString(), Multimedia.class);
                log.info("收到网关多媒体数据multimedia={}", JSONObject.toJSONString(multimedia));
                if (multimedia.getMultimediaType() == MultimediaConstant.MULTIMEDIA_TYPE_PICTURE) {
                    multimediaService.gatewayMultimediaInsert(multimedia);
                } else {
                    log.warn("暂时不支持非图像类型多媒体保存");
                    return;
                }
            }

        } catch (Exception e) {
            log.error("MQ消费异常", e);
        }
    }
}
