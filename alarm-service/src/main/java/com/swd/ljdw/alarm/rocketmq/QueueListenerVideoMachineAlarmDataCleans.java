package com.swd.ljdw.alarm.rocketmq;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.dto.mq.VideoMachineAlarmTask;
import com.swd.ljdw.alarm.service.impl.VideoMachineAlarmTaskExecutor;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author 20438
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_VIDEO_ALARM_DATA_CLEAN, consumerGroup = RocketMQConstant.GROUP_VIDEO_ALARM_DATA_CLEAN)
public class QueueListenerVideoMachineAlarmDataCleans implements RocketMQListener<String> {

    @Autowired
    private VideoMachineAlarmTaskExecutor videoMachineAlarmTaskExecutor;

    @Override
    public void onMessage(String respMsg) {
        log.info("[视频设备报警]数据清洗队列收到消息:{}", respMsg);
        try {
            if (StrUtil.isBlank(respMsg)) {
                return;
            }
            executeTask(respMsg);
        } catch (Exception e) {
            log.error("video_alarm_data_cleans_task_queue消费异常,消息:{}", respMsg, e);
        }
    }

    private void executeTask(String respMsg) {
        long start = System.currentTimeMillis();
        log.info("[视频设备报警]数据清洗任务---开始执行，开始时间：{}", start);
        VideoMachineAlarmTask videoMachineAlarmTask = JSON.parseObject(respMsg, VideoMachineAlarmTask.class);
        videoMachineAlarmTaskExecutor.doDataCleansing(videoMachineAlarmTask);
        long end = System.currentTimeMillis();
        log.info("[视频设备报警]数据清洗任务---执行结束，结束时间：{}，执行耗时：{}", end, (end - start));
    }
}
