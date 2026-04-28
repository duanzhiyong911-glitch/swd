package com.swd.ljdw.multimedia.service.mq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.multimedia.constant.MQConstant;
import com.swd.ljdw.multimedia.constant.MultimediaConstant;
import com.swd.ljdw.multimedia.entity.dto.Multimedia;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.service.MultimediaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author ljy
 */
//@Service(QueueListenerMultimedia.BEAN_NAME)
//@Slf4j
//public class QueueListenerMultimedia implements MessageListener {
//
//    public static final String BEAN_NAME = "queueListenerMultimedia";
//    @Autowired
//    private MultimediaService multimediaService;
//
//    @Override
//    public void onMessage(Message msg) {
//        try {
//            String respMsg = new String(msg.getBody(), "UTF-8");
//            MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
//            int msgId = mqMsg.getMsgId();
//            log.info("多媒体队列接收，msgId:" + msgId);
//            if (MQConstant.QUEUE_PICTURE_ID == msgId) {
//                Multimedia multimedia = JSONObject.parseObject(mqMsg.getData().toString(), Multimedia.class);
//                log.info("收到网关多媒体数据multimedia={}", JSONObject.toJSONString(multimedia));
//                if (multimedia.getMultimediaType() == MultimediaConstant.MULTIMEDIA_TYPE_PICTURE) {
//                    multimediaService.gatewayMultimediaInsert(multimedia);
//                } else {
//                    log.warn("暂时不支持非图像类型多媒体保存");
//                    return;
//                }
//            }
//
//        } catch (Exception e) {
//            log.error("MQ消费异常", e);
//        }
//    }
//
//}
