package com.swd.ljdw.general.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.ExportTaskCarLog;
import com.swd.ljdw.general.entity.pojo.ExportTaskCarLogVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/1 15:42
 */
@Mapper
public interface ExportTaskCarLogService extends IService<ExportTaskCarLog> {

    /**
     * 根据历史导出任务id获取历史导出任务关联设备列表
     * @param taskTriggerLogId 历史导出任务id
     * @param pageIndex 页数
     * @param pageSize 页数大小
     * @return ExportTaskCarLogVO
     */
    JsonResult<List<ExportTaskCarLogVO>> getExportTaskCarLogList(Long taskTriggerLogId, Integer pageIndex, Integer pageSize);

    /**
     * 根据历史导出任务id统计数量
     * @param taskTriggerLogId 历史任务id
     * @return Integer
     */
    Integer getCountByTaskTriggerLogId(Long taskTriggerLogId);

    /**
     * 根据历史导出任务id获取设备列表
     * @param taskTriggerLogId 历史导出任务id
     * @return ExportTaskCarLogVO
     */
    List<ExportTaskCarLogVO> getListByTaskTriggerLogId(Long taskTriggerLogId);

    /**
     * 根据历史导出任务id获取单个设备导出文件链接
     * @param taskTriggerLogId 历史导出任务id
     * @return String
     */
    List<String> getExportTaskCarFileList(Long taskTriggerLogId);
}
