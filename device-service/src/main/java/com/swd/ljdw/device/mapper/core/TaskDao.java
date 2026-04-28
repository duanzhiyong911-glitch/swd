package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.pojo.Task;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 *
 */
public interface TaskDao {

    List<Task> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    void update(Task task);

    Task selectById(@Param("task_id") Long taskId);

    void insert(Task task);

    void removeByIds(@Param("array") List<Long> taskIds);

    void deleteBatch(Map<String, Object> params);

    void deleteAll(Map<String, Object> params);



    List<Task> getByTaskIds(Map<String, Object> params);

    Task selectByUser(Map<String, Object> map);
}
