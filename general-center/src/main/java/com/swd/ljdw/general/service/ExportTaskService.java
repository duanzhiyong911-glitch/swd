package com.swd.ljdw.general.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskDTO;
import com.swd.ljdw.general.entity.pojo.ExportTaskMq;
import com.swd.ljdw.general.entity.pojo.ExportTaskVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/1 15:41
 */
@Mapper
public interface ExportTaskService extends IService<ExportTask> {

    /**
     * 导出任务列表查询
     * @param exportTaskDTO 导出任务DTO
     * @return ExportTaskVO
     */
    JsonResult<List<ExportTaskVO>> getExportTaskList(ExportTaskDTO exportTaskDTO);

    /**
     * 添加导出任务
     * @param exportTaskDTO 导出任务DTO
     * @param user 用户
     * @return ExportTaskVO
     */
    ExportTask addExportTask(ExportTaskDTO exportTaskDTO, TokenUser user);

    ExportTaskVO processVo(ExportTaskDTO exportTaskDTO, ExportTask exportTask, TokenUser user);

    /**
     * 更新导出任务
     * @param exportTaskDTO 导出任务DTO
     * @return ExportTaskVO
     */
    ExportTaskVO updateExportTask(ExportTaskDTO exportTaskDTO);

    /**
     * 根据导出任务id查询
     * @param taskId 任务id
     * @return ExportTaskVO
     */
    ExportTaskVO getExportTaskById(Long taskId);

    /**
     * 根据任务id删除
     * @param taskId 任务id
     */
    void deleteExportTask(Long taskId);

    /**
     * 处理手动导出任务
     * @param exportTaskMq 导出任务
     */
    void handleManualExportTask(ExportTaskMq exportTaskMq);

    /**
     * 处理定时导出任务
     * @param exportTaskMq 导出任务
     * @param exportFrequency 导出周期
     */
    void handleTimedExportTask(ExportTaskMq exportTaskMq, String exportFrequency);
}
