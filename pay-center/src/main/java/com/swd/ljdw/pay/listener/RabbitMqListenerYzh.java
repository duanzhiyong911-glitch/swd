package com.swd.ljdw.pay.listener;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.pay.constant.RocketConstant;
import com.swd.ljdw.pay.entity.po.MqMsg;
import com.swd.ljdw.pay.entity.po.MqSendNotify;
import com.swd.ljdw.pay.service.MQProducer;
import com.swd.ljdw.pay.service.impl.YzhMqServiceImpl;
import com.swd.ljdw.pay.util.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketConstant.TOPIC_YZH_PAY_CALLBACK,
        consumerGroup = RocketConstant.GROUP_YZH_PAY_CALLBACK
)
public class RabbitMqListenerYzh implements RocketMQListener<MessageExt> {

    @Autowired
    private YzhMqServiceImpl yzhMqServiceImpl;

    @Autowired
    private MQProducer mqProducer;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        if (StrUtil.isBlank(respMsg)) {
            return;
        }
        log.info("云账户支付回调[{}]收到消息={}", RocketConstant.GROUP_YZH_PAY_CALLBACK, respMsg);
        MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
        String orderId = String.valueOf(mqMsg.getData());
        MqSendNotify update = new MqSendNotify();
        MqSendNotify notify = yzhMqServiceImpl.query(orderId);
        try {
            if (notify == null) {
                log.info("数据库不存在此消息{}，消息无效,确认ack处理掉", orderId);
                return;
            }
            //发送给对应的平台
            String resultStr = yzhMqServiceImpl.callback(notify, orderId);
            //处理回调结果
            update.setOutTradeNo(orderId);
            if (resultStr.contains("SUCCESS")) {
                //设置发送成功时间
                update.setEndTime(new Date());
                yzhMqServiceImpl.update(update);
                //手动ack
                log.info("消息 {} 返回SUCCESS,已被消费,确认ack处理掉", orderId);
            } else {
                //手动ack
                log.info("消息 {} 返回FAIL,已被消费,确认ack处理掉", orderId);
                retry(notify, orderId);
            }
        } catch (Exception e) {
            log.info("消息 {} 处理异常,已被消费,确认ack处理掉", orderId);
            log.error("消息 {} 处理异常,已被消费,确认ack处理掉", orderId);
            LogUtil.error(e.getMessage(), e);
            //手动ack
            retry(notify, orderId);
        }
    }

//    public void listenerOrdinaryQueue(String orderId, Channel channel, Message message) throws IOException {
//        MqSendNotify update = new MqSendNotify();
//        MqSendNotify notify = yzhMqServiceImpl.query(orderId);
//        try {
//            if (notify == null) {
//                log.info("数据库不存在此消息{}，消息无效,确认ack处理掉", orderId);
//                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
//                return;
//            }
//            //发送给对应的平台
//            String resultStr = yzhMqServiceImpl.callback(notify, orderId);
//            //处理回调结果
//            update.setOutTradeNo(orderId);
//            if (resultStr.contains("SUCCESS")) {
//                //设置发送成功时间
//                update.setEndTime(new Date());
//                yzhMqServiceImpl.update(update);
//                //手动ack
//                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
//                log.info("消息 {} 返回SUCCESS,已被消费,确认ack处理掉", orderId);
//            } else {
//                //手动ack
//                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
//                log.info("消息 {} 返回FAIL,已被消费,确认ack处理掉", orderId);
//                retry(notify, orderId);
//            }
//        } catch (Exception e) {
//            log.info("消息 {} 处理异常,已被消费,确认ack处理掉", orderId);
//            log.error("消息 {} 处理异常,已被消费,确认ack处理掉", orderId);
//            LogUtil.error(e.getMessage(), e);
//            //手动ack
//            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
//            retry(notify, orderId);
//        }
//
//    }
//
    private void retry(MqSendNotify notify, String orderId) {
        Integer retryCount = notify.getRetryCount();
        //回到延时队列  重试两次内延时5秒，
        //重试次数+1
        retryCount = retryCount + 1;
        MqSendNotify sendNotify = MqSendNotify.builder().
                outTradeNo(orderId)
                .retryCount(retryCount)
                .correlationDataId(notify.getCorrelationDataId())
                .build();
        yzhMqServiceImpl.update(sendNotify);
        if (retryCount <= 2) {
            log.info("消息 {} 第二次投递", notify.getOutTradeNo());
            MqMsg<String> mqMsg = new MqMsg<>();
            mqMsg.setData(notify.getOutTradeNo());
            mqProducer.sendDelayMsg(JSON.toJSONString(mqMsg), RocketConstant.YZH_FIRST_DELAY_TIME);
        } else if (retryCount == 3) {
            log.info("消息 {} 第三次投递", notify.getOutTradeNo());
            MqMsg<String> mqMsg = new MqMsg<>();
            mqMsg.setData(notify.getOutTradeNo());
            mqProducer.sendDelayMsg(JSON.toJSONString(mqMsg), RocketConstant.YZH_SECOND_DELAY_TIME);
        } else {
            log.info("消息 {} 重试次数超过三次，不再重试", notify.getOutTradeNo());
        }
    }

}
