package com.swd.ljdw.multimedia.service.mq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.multimedia.entity.dto.VoiceDownloadTask;
import com.swd.ljdw.multimedia.service.VoiceDownloadTaskService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2023/6/19
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_VOICE_DOWNLOAD_TASK, consumerGroup = RocketMQConstant.GROUP_VOICE_DOWNLOAD_TASK)
public class QueueListenerVoiceDownloadTask implements RocketMQListener<String> {

    @Autowired
    private VoiceDownloadTaskService voiceDownloadTaskService;

    @Override
    public void onMessage(String respMsg) {
        try {
            log.info("queueListenerVoiceDownloadTask收到数据 {}", respMsg);
            VoiceDownloadTask voiceDownloadTask = JSON.parseObject(respMsg, VoiceDownloadTask.class);
            voiceDownloadTaskService.processTask(voiceDownloadTask);
            log.info("queueListenerVoiceDownloadTask完成 {}", JSON.toJSONString(voiceDownloadTask));
        } catch (Exception e) {
            log.error("queueListenerVoiceDownloadTask数据{}，MQ消费异常", respMsg, e);
        }
    }
}
