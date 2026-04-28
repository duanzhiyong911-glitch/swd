package com.swd.ljdw.general.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.ExportTaskTriggerLog;
import com.swd.ljdw.general.entity.pojo.ExportTaskTriggerLogDTO;
import com.swd.ljdw.general.entity.pojo.ExportTaskTriggerLogVO;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/1 15:43
 */
public interface ExportTaskTriggerLogService extends IService<ExportTaskTriggerLog> {

    /**
     * 导出任务文件列表查询
     * @param exportTaskTriggerLogDTO 导出任务执行日志DTO
     * @return ExportTaskTriggerLogVO
     */
    JsonResult<List<ExportTaskTriggerLogVO>> getList(ExportTaskTriggerLogDTO exportTaskTriggerLogDTO);

    /**
     * 根据任务id查询
     * @param taskId 任务id
     * @return ExportTaskTriggerLogVO
     */
    List<ExportTaskTriggerLogVO> getByTaskId(Long taskId);

}
