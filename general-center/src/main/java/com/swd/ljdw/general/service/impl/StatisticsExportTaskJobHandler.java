package com.swd.ljdw.general.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskMq;
import com.swd.ljdw.general.entity.pojo.MqMsg;
import com.swd.ljdw.general.service.ExportTaskService;
import com.swd.ljdw.general.service.mq.MQProducer;
import com.swd.ljdw.general.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description 统计报表导出
 * @Author ZCone
 * @Since 2023/7/11 9:46
 */
@Component
public class StatisticsExportTaskJobHandler {

    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private ExportTaskService exportTaskService;

    public void handleDailySta() {
        List<ExportTask> exportTaskIdList = getExportTaskList(ExportTaskConstant.ExportFrequency.DAILY);
        for (ExportTask exportTask : exportTaskIdList) {
            ExportTaskMq data = new ExportTaskMq();
            data.setExportTask(exportTask);
            data.setUser(JSON.parseObject(exportTask.getJsonUser(), TokenUser.class));
            MqMsg<ExportTaskMq> mqMsg = new MqMsg<>();
            mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_TIMED_DAILY);
            mqMsg.setData(data);

//            ExportTask mqData = new ExportTask();
//            mqData.setId(exportTask.getId());
//            mqData.setTaskName(exportTask.getTaskName());
//            mqData.setExportMethod(exportTask.getExportMethod());
//            MqMsg<ExportTask> mqMsg = new MqMsg<>();
//            mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_TIMED_DAILY);
//            mqMsg.setData(mqData);
            mqProducer.sendExportTaskQueue(RocketMQConstant.TOPIC_EXPORT_TASK, JSONObject.toJSONString(mqMsg));
        }
    }

    public void handleWeeklySta() {
        List<ExportTask> exportTaskList = getExportTaskList(ExportTaskConstant.ExportFrequency.WEEKLY);
        for (ExportTask exportTask : exportTaskList) {
            ExportTaskMq data = new ExportTaskMq();
            data.setExportTask(exportTask);
            data.setUser(JSON.parseObject(exportTask.getJsonUser(), TokenUser.class));
            MqMsg<ExportTaskMq> mqMsg = new MqMsg<>();
            mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_TIMED_WEEKLY);
            mqMsg.setData(data);

//            ExportTask mqData = new ExportTask();
//            mqData.setId(exportTask.getId());
//            mqData.setTaskName(exportTask.getTaskName());
//            mqData.setExportMethod(exportTask.getExportMethod());
//            MqMsg<ExportTask> mqMsg = new MqMsg<>();
//            mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_TIMED_WEEKLY);
//            mqMsg.setData(mqData);
            mqProducer.sendExportTaskQueue(RocketMQConstant.TOPIC_EXPORT_TASK, JSONObject.toJSONString(mqMsg));
        }
    }

    public void handleMonthlySta() {
        List<ExportTask> exportTaskList = getExportTaskList(ExportTaskConstant.ExportFrequency.MONTHLY);
        for (ExportTask exportTask : exportTaskList) {
            ExportTaskMq data = new ExportTaskMq();
            data.setExportTask(exportTask);
            data.setUser(JSON.parseObject(exportTask.getJsonUser(), TokenUser.class));
            MqMsg<ExportTaskMq> mqMsg = new MqMsg<>();
            mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_TIMED_MONTHLY);
            mqMsg.setData(data);

//            ExportTask mqData = new ExportTask();
//            mqData.setId(exportTask.getId());
//            mqData.setTaskName(exportTask.getTaskName());
//            mqData.setExportMethod(exportTask.getExportMethod());
//            MqMsg<ExportTask> mqMsg = new MqMsg<>();
//            mqMsg.setData(mqData);
//            mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_TIMED_MONTHLY);
            mqProducer.sendExportTaskQueue(RocketMQConstant.TOPIC_EXPORT_TASK, JSONObject.toJSONString(mqMsg));
        }
    }

    private List<ExportTask> getExportTaskList(String exportFrequency) {
        List<ExportTask> list = exportTaskService.list();
        return list.stream()
                .filter(val -> Objects.equals(val.getExportMethod(), ExportTaskConstant.ExportMethod.TIMED_TASK_EXPORT)
                            && StringUtil.isNotBlank(val.getExportFrequency())
                            && val.getExportFrequency().contains(String.valueOf(exportFrequency)))
                .collect(Collectors.toList());
    }

}
