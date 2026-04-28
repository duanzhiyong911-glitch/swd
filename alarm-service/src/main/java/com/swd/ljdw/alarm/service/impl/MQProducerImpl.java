package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.constant.OpenSourceAlarmCompensation;
import com.swd.ljdw.alarm.entity.dto.VideoMachineAlarmTaskDto;
import com.swd.ljdw.alarm.entity.dto.mq.*;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.selector.SelectMessageQueueByHash;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author LSY
 * @since 2023/8/21
 */
@Slf4j
@Service
public class MQProducerImpl implements MQProducer {
    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Override
    public void sendAppPushAlarm(String msg) {
//        send(RocketMQConstant.TOPIC_APP_PUSH_ALARM, msg);
    }

    @Override
    public void sendAppPushOrderResp(String msg) {
        send(RocketMQConstant.TOPIC_APP_PUSH_ORDER_RESP, msg);
    }

    @Override
    public void sendEmailPushAlarm(String msg) {
//        send(RocketMQConstant.TOPIC_EMAIL_PUSH_ALARM, msg);
    }

    @Override
    public void sendEmailPush(String msg) {
        send(RocketMQConstant.TOPIC_EMAIL_PUSH, msg);
    }

    @Override
    public void sendOpenSourceLocation(String msg) {
        send(RocketMQConstant.TOPIC_OPEN_SOURCE_LOCATION, msg);
    }

    @Override
    public void sendCarFinceAlarm(String msg) {
        send(RocketMQConstant.TOPIC_CARFINCE_ALARM, msg);
    }

    @Override
    public void sendOpenSourceAlarm(String msg) {
        send(RocketMQConstant.TOPIC_OPEN_SOURCE_ALARM, msg);
    }

    @Override
    public void sendOpenSourceAlarmCompensation(String msg, OpenSourceAlarmCompensation compensation) {
        sendDelayAny(RocketMQConstant.TOPIC_OPEN_SOURCE_ALARM_COMPENSATION, msg, compensation.getSeconds());
    }

    @Override
    public void sendCarInfoMsg(CarInfoMsgDto carInfoMsg) {
        MqMsgDto mqMsg = new MqMsgDto();
        mqMsg.setMsgId(MqMsgIdConstant.QUEUE_CAR_INFO_ID);
        mqMsg.setData(carInfoMsg);
        String msg = JSONObject.toJSONString(mqMsg);
        sendOrder(RocketMQConstant.TOPIC_CAR_INFO, msg, carInfoMsg.getImei());
    }

    @Override
    public void sendPunchAlarm(RemotePunchRecordDto punchRecord) {
        send(RocketMQConstant.TOPIC_PUNCH_ALARM, JSON.toJSONString(punchRecord));
    }


    @Override
    public void sendAlarm(PositionDto position) {
        send(RocketMQConstant.TOPIC_ALARM, JSON.toJSONString(position));
    }

    @Override
    public void sendPushTw(PositionDto position, Integer msgId) {
        MqMsgDto mqMsg = new MqMsgDto();
        mqMsg.setMsgId(msgId);
        mqMsg.setData(position);
        String msg = JSONObject.toJSONString(mqMsg);
        send(RocketMQConstant.TOPIC_PUSH_TW, msg);
    }

    @Override
    public void sendDelayAccOffMsg(CarInfoChangeMsgDto carInfoChangeMsg) {
        String msg = JSON.toJSONString(carInfoChangeMsg);
        sendDelayAny(RocketMQConstant.TOPIC_DELAY_ACC_OFF, msg, 30);
    }

    @Override
    public void sendCmdToGatewayProtocol(String topic, TerControlDto terControl) {
        MqMsgDto mqMsg = new MqMsgDto();
        mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_CONTROL_TER);
        mqMsg.setData(terControl);
        String msg = JSONObject.toJSONString(mqMsg);
        send(topic, msg);
    }

    @Override
    public void sendKingmedAssetsLocation(PositionDto position) {
        send(RocketMQConstant.getTopicOpenLocationWithTags(RocketMQConstant.TAG_OPEN_LOCATION_KINGMED), JSON.toJSONString(position));
    }

    @Override
    public void sendHellogilAssetsLocation(PositionDto position) {
        send(RocketMQConstant.getTopicOpenLocationWithTags(RocketMQConstant.TAG_OPEN_LOCATION_HELLOGIL), JSON.toJSONString(position));
    }

    @Override
    public void sendAisimAssetsLocation(PositionDto position) {
        send(RocketMQConstant.getTopicOpenLocationWithTags(RocketMQConstant.TAG_OPEN_LOCATION_AISIM), JSON.toJSONString(position));
    }

    @Override
    public void sendTwRmLocation(PositionDto position) {
        send(RocketMQConstant.getTopicOpenLocationWithTags(RocketMQConstant.TAG_OPEN_LOCATION_TW_RM), JSON.toJSONString(position));
    }

    @Override
    public void sendAppPushMsg(AppPushMsgDto appPushMsgDto) {
        send(RocketMQConstant.TOPIC_APP_PUSH_MSG, JSON.toJSONString(appPushMsgDto));
    }

    @Override
    public void sendVideoMachineAlarmDataCleansQueue(VideoMachineAlarmTaskDto videoMachineAlarmTask) {
        send(RocketMQConstant.TOPIC_VIDEO_ALARM_DATA_CLEAN, JSON.toJSONString(videoMachineAlarmTask));
    }

    /**
     * 普通消息
     */
    private SendResult send(String topic, String body) {
        log.info("send. topic:{}, body:{}", topic, body);
        return rocketMQTemplate.syncSend(topic, body);
    }

    /**
     * 异步发送
     */
    private void asyncSend(String topic, String body, SendCallback callback) {
        rocketMQTemplate.asyncSend(topic, body, callback);
    }

    /**
     * 顺序消息
     */
    private void sendOrder(String topic, String body, String hash) {
        log.info("sendOrder. topic:{}, body:{}, hash:{}", topic, body, hash);
        rocketMQTemplate.sendOneWayOrderly(topic, body, hash);
    }

    /**
     * 延迟消息+顺序消息,比如希望1秒之后吧消息发送到指定队列，任意时间
     **/
    private SendResult sendDelayOrderAny(String topic, String body, String hash, int seconds) throws Exception {
        DefaultMQProducer producer = rocketMQTemplate.getProducer();
        producer.start();
        Message message = new Message(topic, body.getBytes());
        message.setDelayTimeSec(seconds);
        SendResult result = producer.send(message, new SelectMessageQueueByHash(), hash);
        producer.shutdown();
        return result;
    }

    /**
     * 延迟消息任意时间
     * seconds:秒
     */
    private SendResult sendDelayAny(String topic, String body, int seconds) {
        return rocketMQTemplate.syncSendDelayTimeSeconds(topic, body, seconds);
    }

    @Override
    public void sendInsertPosition(String body, String hash) {
        sendOrder(RocketMQConstant.TOPIC_INSERT_POSITION, body, hash);
    }

    @Override
    public void sendPosLogInsertPosition(String body, String hash) {
        sendOrder(RocketMQConstant.TOPIC_POS_LOG_INSERT, body, hash);
    }

    @Override
    public void sendInsertBluetoothPosition(String body, String hash) {
        sendOrder(RocketMQConstant.TOPIC_INSERT_POSITION_BLUETOOTH, body, hash);
    }
}
