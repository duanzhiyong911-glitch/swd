package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.entity.dto.VoiceDownloadTask;
import com.swd.ljdw.multimedia.entity.dto.req.VoiceDownloadTaskReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.VoiceDownloadTaskResDto;

import java.util.List;

/**
 * @author LSY
 * @since 2023/6/29
 */
public interface VoiceDownloadTaskService {
    void processTask(VoiceDownloadTask voiceDownloadTask);

    /**
     * 获取录音下载任务列表
     * @param carId 车辆id
     * @param taskId 上次查找最后一个任务id，不传从第一个开始
     * @return 任务列表
     */
    List<VoiceDownloadTaskResDto> getTaskList(Long carId, Long taskId);

    /**
     * 新增录音下载任务
     * @param voiceDownloadTaskDTO 录音下载任务
     * @return 录音下载任务
     */
    VoiceDownloadTaskResDto addTask(VoiceDownloadTaskReqDto voiceDownloadTaskDTO);

    /**
     * 查看录音下载任务
     * @param taskId 录音下载任务id
     * @return 录音下载任务
     */
    VoiceDownloadTaskResDto getTask(Long taskId);

    /**
     * 删除录音下载任务
     * @param user 用户，用于校验操作权限
     * @param taskId 任务id
     */
    void deleteTask(TokenUser user, Long taskId);
}
