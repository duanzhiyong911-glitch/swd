package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.pojo.Task;

import java.util.List;
import java.util.Map;

/**
 * 自定义任务-异步生成文件下载
 */
public interface TaskService {

    List<Task> getList(CommonBaseReq req);

    Integer getListCount(CommonBaseReq req);

    void update(Task task);

    Task selectById(Long taskId);

    void insert(Task task);

    /**
     * 批量删除
     */
    void removeByIds(List<Long> taskIds, Long entId);

    void deleteBatch(String ids, Long entId);

    void deleteAll(Long entId);

    void handleTask(Task task);

    void asyncHandleCustomTask(Task task);

//    void asyncHandlePunchTask(Task task);

    /**重新执行*/
    void reExecute(TokenUser user, Long taskId);

    void asyncHandleHistoryTraceTask(Task task);

    Map<String, Object> getQueryParams(Task task, EnterpriseDto targetEnt);
}

