package com.swd.ljdw.multimedia.service.mq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.multimedia.constant.MQConstant;
import com.swd.ljdw.multimedia.constant.RocketMqConstant;
import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.entity.po.MergeVoiceTaskEntity;
import com.swd.ljdw.multimedia.rocketmq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author admin
 */
@Slf4j
@Service("mqProducerService")
public class MQProducerServiceImpl implements MQProducerService{
    @Autowired
    private AmqpTemplate amqpTemplateVoiceTotalTime;
    @Autowired
    private AmqpTemplate amqpTemplateUpOrder;

    //切换rocketMq
    @Autowired
    private MQProducer mqProducer;

    @Override
    public void sendVoiceMsg(Voice voice) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_GENERAL_VOICE_ID);
        mqMsg.setData(voice);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("扣除录音余额队列，消息内容={}", msg);
        try {
            //已无用
//            amqpTemplateVoiceTotalTime.send(MQConstant.QUEUE_VOICE_TOTAL_TIME, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
//            amqpTemplateVoiceTotalTime.send(MQConstant.QUEUE_CLIENT_VOICE_TOTAL_TIME, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
            mqProducer.send(RocketMqConstant.TOPIC_CLIENT_VOICE_TOTAL_TIME, JSON.toJSONString(mqMsg));
        } catch (Exception e) {
            log.error("发送扣除录音余额队列，连接RocketMQ异常{}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public void sendHDVoiceMsg(Voice voice) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_HD_VOICE_ID);
        mqMsg.setData(voice);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("扣除高清录音余额队列，消息内容={}", msg);
        try {
            //已无用
//            amqpTemplateVoiceTotalTime.send(MQConstant.QUEUE_VOICE_TOTAL_TIME, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
//            amqpTemplateVoiceTotalTime.send(MQConstant.QUEUE_CLIENT_VOICE_TOTAL_TIME, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
            mqProducer.send(RocketMqConstant.TOPIC_CLIENT_VOICE_TOTAL_TIME, JSON.toJSONString(mqMsg));
        } catch (Exception e) {
            log.error("发送扣除高清录音余额队列，连接RocketMQ异常{}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public void sendCmdReplyMsg(JSONObject data, String serNo) {
        MqMsg mqMsgResp = new MqMsg();
        mqMsgResp.setMsgId(MQConstant.MQ_MSG_ID_CONTROL_DOWN_RSP);
        mqMsgResp.setSerNo(serNo);
        mqMsgResp.setData(data);
        String msg = JSONObject.toJSONString(mqMsgResp);
        log.info("终端回复指令,消息内容={}", msg);
        try {
//            amqpTemplateUpOrder.send(MQConstant.CMD_RESP_QUEUE, new Message(msg.getBytes("UTF-8"), new MessageProperties()));
            mqProducer.send(RocketMQConstant.TOPIC_ORDER_RESPONSE,JSON.toJSONString(mqMsgResp));
        } catch (Exception e) {
            log.error("连接RocketMQ异常{}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public void sendMergeVoiceEvent(Voice voice) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_MERGE_VOICE_EVENT_ID);
        mqMsg.setData(voice);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("录音合并设备：{}，合并事件消息,消息内容={}", voice.getImei(), msg);
        try {
            mqProducer.send(RocketMQConstant.MERGE_QUEUE_VOICE,msg);
        } catch (Exception e) {
            log.error("连接RabbitMQ异常{}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public void sendMergeVoiceTask(MergeVoiceTaskEntity mergeVoiceTask) {
        String msg = JSON.toJSONString(mergeVoiceTask);
        log.info("发送合并录音批量下载任务,消息内容={}", msg);
        try {
            mqProducer.send(RocketMQConstant.MERGE_VOICE_TASK,msg);
        } catch (Exception e) {
            log.error("发送合并录音批量下载任务队列,连接RabbitMQ异常{}", e);
        }
    }

}
