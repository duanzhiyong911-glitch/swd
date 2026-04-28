package com.swd.ljdw.general.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.pojo.ExportTaskCarLog;
import com.swd.ljdw.general.entity.pojo.ExportTaskCarLogVO;
import com.swd.ljdw.general.mapper.core.ExportTaskCarLogMapper;
import com.swd.ljdw.general.service.ExportTaskCarLogService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/1 15:42
 */
@Service
public class ExportTaskCarLogServiceImpl extends ServiceImpl<ExportTaskCarLogMapper, ExportTaskCarLog> implements ExportTaskCarLogService {



    @Override
    public JsonResult<List<ExportTaskCarLogVO>> getExportTaskCarLogList(Long taskTriggerLogId, Integer pageIndex, Integer pageSize) {
        Page<ExportTaskCarLog> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<ExportTaskCarLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExportTaskCarLog::getTaskTriggerLogId, taskTriggerLogId);
        Page<ExportTaskCarLog> exportTaskCarPage = baseMapper.selectPage(page, wrapper);
        return JsonResponseUtil.succ(
                BeanUtil.copyToList(exportTaskCarPage.getRecords(), ExportTaskCarLogVO.class),
                (int) exportTaskCarPage.getTotal(),
                pageIndex,
                pageSize
        );
    }

    @Override
    public Integer getCountByTaskTriggerLogId(Long taskTriggerLogId) {
        LambdaQueryWrapper<ExportTaskCarLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExportTaskCarLog::getTaskTriggerLogId, taskTriggerLogId);
        return baseMapper.selectCount(wrapper).intValue();
    }

    @Override
    public List<ExportTaskCarLogVO> getListByTaskTriggerLogId(Long taskTriggerLogId) {
        LambdaQueryWrapper<ExportTaskCarLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExportTaskCarLog::getTaskTriggerLogId, taskTriggerLogId);
        List<ExportTaskCarLog> exportTaskCarLogs = baseMapper.selectList(wrapper);
        return BeanUtil.copyToList(exportTaskCarLogs, ExportTaskCarLogVO.class);
    }

    @Override
    public List<String> getExportTaskCarFileList(Long taskTriggerLogId) {
        LambdaQueryWrapper<ExportTaskCarLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExportTaskCarLog::getTaskTriggerLogId, taskTriggerLogId);
        List<ExportTaskCarLog> exportTaskCarLogs = baseMapper.selectList(wrapper);
        return exportTaskCarLogs.stream()
                .map(ExportTaskCarLog::getOssObjectName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
