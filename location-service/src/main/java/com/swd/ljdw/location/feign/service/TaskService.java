package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.location.feign.dto.TaskDto;

/**
 * 自定义任务-异步生成文件下载
 */

public interface TaskService {

    void handleTask(TaskDto taskDto);

    TaskDto getById(Long taskId);
}

