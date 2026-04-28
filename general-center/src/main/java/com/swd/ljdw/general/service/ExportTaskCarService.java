package com.swd.ljdw.general.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.entity.pojo.ExportTaskCarVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/1 15:42
 */
@Mapper
public interface ExportTaskCarService extends IService<ExportTaskCar> {

    /**
     * 根据导出任务id获取导出任务关联设备列表
     * @param taskId 导出任务id
     * @param pageIndex 页数
     * @param pageSize 页数大小
     * @return ExportTaskCarVO
     */
    JsonResult<List<ExportTaskCarVO>> getExportTaskCarList(Long taskId, Integer pageIndex, Integer pageSize);

    /**
     * 根据任务id统计关联设备数量
     * @param taskId 任务id
     * @return Integer
     */
    Integer getCountByTaskId(Long taskId);

    /**
     * 根据任务id查询关联设备列表
     * @param taskId 任务id
     * @return ExportTaskCarVO
     */
    List<ExportTaskCar> getListByTaskId(Long taskId);

    /**
     * 根据任务id删除
     * @param taskId 任务id
     */
    void deleteByTaskId(Long taskId);

    /**
     * 根据任务id和imei删除
     * @param imeiList imei集合
     */
    void deleteByTaskIdAndImeiList(Long taskId, List<String> imeiList);
}
