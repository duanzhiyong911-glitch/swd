package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.UserPerfenceConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.pojo.Task;
import com.swd.ljdw.device.feign.UserPerfenceService;
import com.swd.ljdw.device.service.TaskService;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * 异步处理自定义任务
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CAR_TASK,
        consumerGroup = RocketMQConstant.GROUP_CAR_TASK
)
public class QueueListenterCarTask implements RocketMQListener<MessageExt> {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserPerfenceService userPerfenceService;

//	@Autowired
//	private PunchRecordService punchRecordService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");

        Task task = null;
        try {
            if (StringUtil.isBlank(respMsg)) {
                return;
            }
            /**判断消息类型*/
            JSONObject object = JSON.parseObject(respMsg);

            int msgId = object.getIntValue("msgId");
            if (msgId == MqMsgIdConstant.MQ_MSG_ID_CUSTOM) {
                log.info("异步任务导出设备列表, msgId = {}, content={}", msgId, respMsg);
                task = JSONObject.parseObject(object.getString("data"), Task.class);
                fillPerfence(task);
                taskService.asyncHandleCustomTask(task);
            }
            if (msgId == MqMsgIdConstant.MQ_MSG_ID_PUNCH_STA) {
                log.info("异步任务导出打卡统计, msgId = {}, content={}", msgId, respMsg);
                task = JSONObject.parseObject(object.getString("data"), Task.class);
                // 待废弃
//                taskService.asyncHandlePunchTask(task);
            }
            if (msgId == MqMsgIdConstant.MQ_MSG_ID_HISTORY_TRACE) {
                log.info("异步任务导出轨迹回放, msgId = {}, content={}", msgId, respMsg);
                task = JSONObject.parseObject(object.getString("data"), Task.class);
                // 待废弃
                fillPerfence(task);
                taskService.asyncHandleHistoryTraceTask(task);
            } else {
                log.info("<<< 自定义任务收到 未知业务类型 msgId = {} , content = {} >>>", msgId, respMsg);
            }
        } catch (Exception e) {
            log.error("自定义任务导出，MQ消费异常", e);
            task.setState(3);
            task.setUpdateTime(DateTimeUtil.getNowTime());
            taskService.update(task);
        }
    }

    private void fillPerfence(Task task) {
        RemoteUserperfenceDto perfence = userPerfenceService.queryByUserIdAndPerfenceId(task.getEntId(), UserPerfenceConstant.TIME_SCALE);
        if (perfence != null) {
            task.setTimeScale(perfence.getPerfenceString());
        } else {
            task.setTimeScale(UserPerfenceConstant.TIME_SCALE_24.toString());
        }
    }

}
