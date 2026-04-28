package com.swd.ljdw.location.feign.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.device.RemoteTaskService;
import com.swd.ljdw.api.pojo.device.RemoteTask;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.feign.dto.TaskDto;
import com.swd.ljdw.location.feign.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TaskServiceImpl implements TaskService {

    @Autowired
    private RemoteTaskService remoteTaskService;

    @Override
    public void handleTask(TaskDto task) {
        RemoteTask remoteTask = BeanUtil.copyProperties(task, RemoteTask.class);
        remoteTask.setUserToken(task.getUserDtoToken());
        remoteTaskService.handleTask(remoteTask);
    }

    @Override
    public TaskDto getById(Long taskId) {
        JsonResult<RemoteTask> jsonResult = remoteTaskService.getById(taskId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(task -> BeanUtil.copyProperties(task, TaskDto.class))
                .orElse(null);
    }

}
