package com.swd.ljdw.multimedia.rocketmq;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.config.FunctionConfig;
import com.swd.ljdw.multimedia.entity.po.MergeVoiceTaskEntity;
import com.swd.ljdw.multimedia.entity.po.VoicePo;
import com.swd.ljdw.multimedia.enums.MergeVoiceTaskStateEnum;
import com.swd.ljdw.multimedia.service.MergeVoiceTaskService;
import com.swd.ljdw.multimedia.service.VoiceService;
import com.swd.ljdw.multimedia.util.AliFunctionUtil;
import com.swd.ljdw.multimedia.util.AliOSSUtil;
import com.swd.ljdw.multimedia.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = RocketMQConstant.MERGE_VOICE_TASK,
        consumerGroup = RocketMQConstant.GROUP_MERGE_VOICE_TASK
)
public class QueueListenerMergeVoiceTask implements RocketMQListener<MessageExt> {

    private final VoiceService voiceService;
    private final MergeVoiceTaskService mergeVoiceTaskService;
    private final FunctionConfig zipOssFunctionConfig;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = new String(messageExt.getBody(), StandardCharsets.UTF_8);
        log.info("merge_voice_task_queue接收到消息:{}", respMsg);
        MergeVoiceTaskEntity mergeVoiceTaskEntity = JSON.parseObject(respMsg, MergeVoiceTaskEntity.class);
        String imei = mergeVoiceTaskEntity.getImei();
        Long taskId = mergeVoiceTaskEntity.getTaskId();
        Long userId = mergeVoiceTaskEntity.getUserId();
        String taskName = mergeVoiceTaskEntity.getTaskName();
        try {
            // 更新状态为执行中
            LambdaUpdateWrapper<MergeVoiceTaskEntity> executionUpdateWrapper = Wrappers.lambdaUpdate(MergeVoiceTaskEntity.class);
            executionUpdateWrapper.set(MergeVoiceTaskEntity::getState, MergeVoiceTaskStateEnum.EXECUTION.getState());
            executionUpdateWrapper.set(MergeVoiceTaskEntity::getUpdateTime, DateTimeUtil.getUTCDate());
            executionUpdateWrapper.eq(MergeVoiceTaskEntity::getTaskId, taskId);
            mergeVoiceTaskService.update(executionUpdateWrapper);
            log.info("设备：{}，录音批量下载任务状态 执行中。。。", imei);

            List<String> voiceIds = JSON.parseArray(mergeVoiceTaskEntity.getVoiceIds(), String.class);
            List<VoicePo> voiceListByVoiceIds = voiceService.getVoiceListByVoiceIds(voiceIds, imei);
            if (CollectionUtils.isEmpty(voiceListByVoiceIds)) {
                log.error("设备：{},合并录音任务：{}，批量下载失败！无录音文件。", imei, taskId);
                updateFailedTask(taskId, "批量下载失败！无录音文件。");
                return;
            }

            List<String> ossUrlCollect = voiceListByVoiceIds.stream().map(VoicePo::getOssUrl)
                    .filter(StringUtil::isNotBlank)
                    .collect(Collectors.toList());
            // 替换非法字符
            String sanitizedFilename = taskName.replaceAll("[\\\\/:*?\"<>|]", "_");
            StringJoiner objectName = new StringJoiner("/")
                    .add("mergeVoiceZip")
                    .add(String.valueOf(userId))
                    .add(DateTimeUtil.getNowTimeyyyyMMdd())
                    .add(sanitizedFilename + "_" + taskId + "_" + imei + ".zip");

            String zipObjectName = AliFunctionUtil.zipOss(ossUrlCollect, objectName.toString(), zipOssFunctionConfig);
            String mergeVoiceTaskOssUrl = AliOSSUtil.getUrl(zipObjectName);

            if (StringUtil.isEmpty(mergeVoiceTaskOssUrl)) {
                log.error("设备：{}，合并录音任务：{}，压缩zip文件失败", imei, taskId);
                updateFailedTask(taskId, "压缩zip文件失败");
                return;
            }
            log.info("设备：{}，录音批量下载文件 == 压缩成功", imei);
            MergeVoiceTaskEntity voiceTask = mergeVoiceTaskService.getById(taskId);
            if (!Objects.isNull(voiceTask) && voiceTask.getState().equals(MergeVoiceTaskStateEnum.CANCELED.getState())) {
                // 更新文件路径
                LambdaUpdateWrapper<MergeVoiceTaskEntity> successUpdateWrapper = Wrappers.lambdaUpdate(MergeVoiceTaskEntity.class);
                successUpdateWrapper.set(MergeVoiceTaskEntity::getUrl, mergeVoiceTaskOssUrl);
                successUpdateWrapper.eq(MergeVoiceTaskEntity::getTaskId, taskId);
                mergeVoiceTaskService.update(successUpdateWrapper);
                log.info("设备：{}，合并录音任务：{}，任务被取消，不做状态更新", imei, taskId);
            } else {
                // 更新状态为成功
                LambdaUpdateWrapper<MergeVoiceTaskEntity> successUpdateWrapper = Wrappers.lambdaUpdate(MergeVoiceTaskEntity.class);
                successUpdateWrapper.set(MergeVoiceTaskEntity::getUrl, mergeVoiceTaskOssUrl);
                successUpdateWrapper.set(MergeVoiceTaskEntity::getState, MergeVoiceTaskStateEnum.THE_EXECUTION_WAS_SUCCESSFUL.getState());
                successUpdateWrapper.set(MergeVoiceTaskEntity::getUpdateTime, DateTimeUtil.getUTCDate());
                successUpdateWrapper.eq(MergeVoiceTaskEntity::getTaskId, taskId);
                mergeVoiceTaskService.update(successUpdateWrapper);
                log.info("设备：{}，合并录音任务：{}， == 执行成功！", imei, taskId);
            }
        } catch (Exception e) {
            log.error("设备：{}，合并录音批量下载，MQ消费异常：{}", imei, e);
            updateFailedTask(taskId, e.getMessage());
        }
    }

    /**
     * 任务更新失败
     *
     * @param taskId
     * @param remark
     */
    private void updateFailedTask(Long taskId, String remark) {
        LambdaUpdateWrapper<MergeVoiceTaskEntity> failedUpdateWrapper = Wrappers.lambdaUpdate(MergeVoiceTaskEntity.class);
        failedUpdateWrapper.set(MergeVoiceTaskEntity::getState, MergeVoiceTaskStateEnum.EXECUTION_FAILED.getState());
        failedUpdateWrapper.set(MergeVoiceTaskEntity::getRemark, remark);
        failedUpdateWrapper.set(MergeVoiceTaskEntity::getUpdateTime, DateTimeUtil.getUTCDate());
        failedUpdateWrapper.eq(MergeVoiceTaskEntity::getTaskId, taskId);
        mergeVoiceTaskService.update(failedUpdateWrapper);
    }

}
