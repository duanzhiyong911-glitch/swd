package com.swd.ljdw.general.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskMq;
import com.swd.ljdw.general.service.ExportTaskService;
import com.swd.ljdw.general.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

/**
 * @Description 报表导出任务mq队列消息监听
 * @Author ZCone
 * @Since 2023/7/11 17:08
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_EXPORT_TASK,
        consumerGroup = RocketMQConstant.GROUP_EXPORT_TASK
)
public class QueueListenerExportTask implements RocketMQListener<MessageExt> {

    @Autowired
    private ExportTaskService exportTaskService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        try {
            if (StringUtil.isBlank(respMsg)) {
                return;
            }
            log.info("收到报表导出任务消息，content={}", respMsg);
            JSONObject jsonObject = JSON.parseObject(respMsg);
            int msgId = jsonObject.getIntValue("msgId");
            ExportTaskMq exportTaskMq = JSON.parseObject(jsonObject.getString("data"), ExportTaskMq.class);
            if (Objects.equals(msgId, MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_MANUAL)) {
                log.info("处理手动导出任务消息，msgId={}，content={}", msgId, exportTaskMq);
                exportTaskService.handleManualExportTask(exportTaskMq);
            } else if (Objects.equals(msgId, MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_TIMED_DAILY)) {
                log.info("处理每日定时导出任务消息，msgId={}，content={}", msgId, respMsg);
                exportTaskService.handleTimedExportTask(exportTaskMq, ExportTaskConstant.ExportFrequency.DAILY);
            } else if (Objects.equals(msgId, MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_TIMED_WEEKLY)) {
                log.info("处理每周定时导出任务消息，msgId={}，content={}", msgId, respMsg);
                exportTaskService.handleTimedExportTask(exportTaskMq, ExportTaskConstant.ExportFrequency.WEEKLY);
            } else if (Objects.equals(msgId, MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_TIMED_MONTHLY)) {
                log.info("处理每月定时导出任务消息，msgId={}，content={}", msgId, respMsg);
                exportTaskService.handleTimedExportTask(exportTaskMq, ExportTaskConstant.ExportFrequency.MONTHLY);
            }
        } catch (Exception e) {
            log.error("收到报表导出任务消息异常，error=",e);
        }
    }

}
