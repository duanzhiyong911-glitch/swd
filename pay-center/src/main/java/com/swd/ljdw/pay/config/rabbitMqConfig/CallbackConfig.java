//package com.swd.ljdw.pay.config.rabbitMqConfig;
//
//
//import com.alibaba.fastjson.JSON;
//
//import com.swd.ljdw.pay.constant.SendStatusEnum;
//import com.swd.ljdw.pay.entity.po.MqSendNotify;
//import com.swd.ljdw.pay.mapper.core.MqMapper;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.amqp.core.Message;
//import org.springframework.amqp.rabbit.connection.CorrelationData;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Configuration;
//
//import javax.annotation.PostConstruct;
//import java.text.MessageFormat;
//
//@Configuration
//@Slf4j
//public class CallbackConfig {
//
//    @Autowired
//    RabbitTemplate rabbitTemplate;
//
//    @Autowired
//    private MqMapper mqMapper;
//
//    @PostConstruct
//    public void initRabbitTemplate() {
//        rabbitTemplate.setConfirmCallback(new RabbitTemplate.ConfirmCallback() {
//
//            @Override
//            public void confirm(CorrelationData correlationData, boolean ack, String cause) {
//                log.info("=============ConfirmCallback触发=========== id：{}，ack:{},cause:{}", correlationData.getId(), ack, cause);
//                MqSendNotify notify = new MqSendNotify();
//                notify.setCorrelationDataId(correlationData.getId());
//                //如果回调这个默认成功，设置为发送成功
//                if (ack) {
//                    notify.setSendStatus(SendStatusEnum.SEND_SUCCESS.getSendStatus());
//                    mqMapper.update(notify);
//                } else {
//                    notify.setSendStatus(SendStatusEnum.SEND_FAIL.getSendStatus());
//                    mqMapper.update(notify);
//                }
//            }
//
//        });
//
//        rabbitTemplate.setReturnCallback(new RabbitTemplate.ReturnCallback() {
//            @Override
//            public void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey) {
//                log.info("=============returnCallback触发。消息路由到queue失败,消息为：" + message);
//                log.info(MessageFormat.format("消息发送ReturnCallback:{0},{1},{2},{3},{4},{5}", message, replyCode, replyText, exchange, routingKey));
//                //如果回调这个证明不成功，应该归为发送失败
//                String body = new String(message.getBody());
//                String outTradeNo = JSON.parseObject(body, String.class);
//                MqSendNotify notify = new MqSendNotify();
//                notify.setOutTradeNo(outTradeNo);
//                notify.setSendStatus(SendStatusEnum.SEND_FAIL.getSendStatus());
//                mqMapper.update(notify);
//            }
//        });
//    }
//}
