package com.swd.ljdw.pay.listener;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.pay.constant.RocketConstant;
import com.swd.ljdw.pay.constant.WebPayType;
import com.swd.ljdw.pay.entity.dto.OrderVO;
import com.swd.ljdw.pay.entity.dto.StripeVO;
import com.swd.ljdw.pay.entity.po.MqMsg;
import com.swd.ljdw.pay.entity.po.MqSendNotify;
import com.swd.ljdw.pay.service.MQProducer;
import com.swd.ljdw.pay.service.MqService;
import com.swd.ljdw.pay.service.PayService;
import com.swd.ljdw.pay.util.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;


@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketConstant.callbackTopic,
        consumerGroup = RocketConstant.callbackGroupId
)
public class RabbitMqListenerTest implements RocketMQListener<MessageExt> {

    @Qualifier("mqServiceImpl")
    @Autowired
    private MqService mqService;

    @Autowired
    private PayService payService;

    @Autowired
    private MQProducer mqProducer;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        String outTradeNo = null;
        MqSendNotify notify = null;

        if (StrUtil.isBlank(respMsg)) {
            return;
        }
        log.info("paycenter[{}]收到消息={}", RocketConstant.callbackGroupId, respMsg);
        MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
        outTradeNo = String.valueOf(mqMsg.getData());
        MqSendNotify update = new MqSendNotify();
        notify = mqService.query(outTradeNo);
        if (notify == null){
            log.info("数据库不存在此消息{}，消息无效,确认ack处理掉", outTradeNo);
            return;
        }
        OrderVO order = payService.queryOrder(outTradeNo);
        if (Objects.equals(order.getPayType(), WebPayType.STRIPE_3)) {
            StripeVO stripeVO = payService.queryStripeOrderDetail(order.getOutTradeNo());
            if (Objects.nonNull(stripeVO)) {
                order.setStripeAmount(stripeVO.getStripe_amount());
                order.setStripeRealAmount(stripeVO.getStripe_real_amount());
                order.setStripeCharge(stripeVO.getStripe_charge());
            }
        }
        //发送给对应的平台
        String resultStr = mqService.callback(notify,outTradeNo);
        //处理回调结果
        update.setOutTradeNo(outTradeNo);
        if (resultStr.contains("SUCCESS")){
            //设置发送成功时间
            update.setEndTime(new Date());
            mqService.update(update);
            log.info("消息 {} 返回SUCCESS,已被消费,确认ack处理掉", outTradeNo);
        }else {
            log.info("消息 {} 返回FAIL,需要重新消费", outTradeNo);
            throw new RuntimeException(String.format("第%s次处理失败。。。",messageExt.getReconsumeTimes()));
        }
    }
//
//    public void listenerOrdinaryQueue(String outTradeNo, Channel channel, Message message) throws InterruptedException, IOException {
//        MqSendNotify update = new MqSendNotify();
//        MqSendNotify notify = mqService.query(outTradeNo);
//        try {
//            OrderVO order = payService.queryOrder(outTradeNo);
//            if (notify == null){
//                log.info("数据库不存在此消息{}，消息无效,确认ack处理掉", outTradeNo);
//                channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
//                return;
//            }
//            if (Objects.equals(order.getPayType(), WebPayType.STRIPE_3)) {
//                StripeVO stripeVO = payService.queryStripeOrderDetail(order.getOutTradeNo());
//                if (Objects.nonNull(stripeVO)) {
//                    order.setStripeAmount(stripeVO.getStripe_amount());
//                    order.setStripeRealAmount(stripeVO.getStripe_real_amount());
//                    order.setStripeCharge(stripeVO.getStripe_charge());
//                }
//            }
//            //发送给对应的平台
//            String resultStr = mqService.callback(notify,outTradeNo);
//            //String result = JSON.parseObject(resultStr, String.class);
//            //处理回调结果
//            update.setOutTradeNo(outTradeNo);
//            if (resultStr.contains("SUCCESS")){
//                //设置发送成功时间
//                update.setEndTime(new Date());
//                mqService.update(update);
//                //手动ack
//                channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
//                log.info("消息 {} 返回SUCCESS,已被消费,确认ack处理掉", outTradeNo);
//            }else {
//                //手动ack
//                channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
//                log.info("消息 {} 返回FAIL,已被消费,确认ack处理掉", outTradeNo);
//                retry(notify,outTradeNo);
//            }
//        }catch (Exception e){
//            log.info("消息 {} 处理异常,已被消费,确认ack处理掉", outTradeNo);
//            log.error("消息 {} 处理异常,已被消费,确认ack处理掉", outTradeNo);
//            LogUtil.error(e.getMessage(),e);
//            //手动ack
//            channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
//            retry(notify,outTradeNo);
//        }
//
//    }
//
//    private void retry(MqSendNotify notify,String outTradeNo) {
//        Integer retryCount = notify.getRetryCount();
//        //回到延时队列  重试两次内延时5秒，
//        //重试次数+1
//        retryCount = retryCount + 1;
//        MqSendNotify sendNotify = MqSendNotify.builder().outTradeNo(outTradeNo).retryCount(retryCount).correlationDataId(notify.getCorrelationDataId()).build();
//        mqService.update(sendNotify);
//        if (retryCount <= 2){
//            log.info("消息 {} 第二次投递", notify.getOutTradeNo());
//            mqProducer.sendDelayMsg(notify.getOutTradeNo(),RocketConstant.firstDelayTime);
//        }else if (retryCount == 3){
//            log.info("消息 {} 第三次投递", notify.getOutTradeNo());
//            mqProducer.sendDelayMsg(notify.getOutTradeNo(),RocketConstant.secondDelayTime);
//        }else {
//            log.info("消息 {} 重试次数超过三次，不再重试", notify.getOutTradeNo());
//        }
//    }


}
