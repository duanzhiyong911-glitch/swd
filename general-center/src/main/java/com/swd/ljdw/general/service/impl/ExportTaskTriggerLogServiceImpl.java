package com.swd.ljdw.general.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.entity.pojo.ExportTaskTriggerLog;
import com.swd.ljdw.general.entity.pojo.ExportTaskTriggerLogDTO;
import com.swd.ljdw.general.entity.pojo.ExportTaskTriggerLogVO;
import com.swd.ljdw.general.mapper.core.ExportTaskTriggerLogMapper;
import com.swd.ljdw.general.service.ExportTaskCarLogService;
import com.swd.ljdw.general.service.ExportTaskCarService;
import com.swd.ljdw.general.service.ExportTaskTriggerLogService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/1 15:43
 */
@Service
public class ExportTaskTriggerLogServiceImpl extends ServiceImpl<ExportTaskTriggerLogMapper, ExportTaskTriggerLog> implements ExportTaskTriggerLogService {

    @Autowired
    private ExportTaskCarLogService exportTaskCarLogService;
    @Autowired
    private ExportTaskCarService exportTaskCarService;

    @Override
    public JsonResult<List<ExportTaskTriggerLogVO>> getList(ExportTaskTriggerLogDTO exportTaskTriggerLogDTO) {
        Integer pageIndex = exportTaskTriggerLogDTO.getPageIndex();
        Integer pageSize = exportTaskTriggerLogDTO.getPageSize();
        String startTime = exportTaskTriggerLogDTO.getStartTime();
        String endTime = exportTaskTriggerLogDTO.getEndTime();

        Page<ExportTaskTriggerLog> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<ExportTaskTriggerLog> wrapper = new LambdaQueryWrapper<>();
        if (Objects.nonNull(startTime) && Objects.nonNull(endTime)) {
            long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, true);
            if (diffDays < 0 || diffDays > 31) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            wrapper.gt(ExportTaskTriggerLog::getCreateTime, startTime);
            wrapper.lt(ExportTaskTriggerLog::getCreateTime, endTime);
        }
        if (Objects.nonNull(exportTaskTriggerLogDTO.getTaskId())) {
            wrapper.eq(ExportTaskTriggerLog::getTaskId, exportTaskTriggerLogDTO.getTaskId());
        }
        if (Objects.nonNull(exportTaskTriggerLogDTO.getEntId())) {
            wrapper.eq(ExportTaskTriggerLog::getEntId, exportTaskTriggerLogDTO.getEntId());
        }
        if (Objects.nonNull(exportTaskTriggerLogDTO.getExportType())) {
            wrapper.eq(ExportTaskTriggerLog::getExportType, exportTaskTriggerLogDTO.getExportType());
        }
        wrapper.orderByDesc(ExportTaskTriggerLog::getCreateTime);
        Page<ExportTaskTriggerLog> exportTaskTriggerLogPage = baseMapper.selectPage(page, wrapper);
        List<ExportTaskTriggerLogVO> exportTaskTriggerLogVos = BeanUtil.copyToList(exportTaskTriggerLogPage.getRecords(), ExportTaskTriggerLogVO.class);
        for (ExportTaskTriggerLogVO exportTaskTriggerLogVo : exportTaskTriggerLogVos) {
            List<ExportTaskCar> listByTaskId = exportTaskCarService.getListByTaskId(exportTaskTriggerLogVo.getTaskId());
//            Integer exportTaskCarLogCount = exportTaskCarLogService.getCountByTaskTriggerLogId(exportTaskTriggerLogVo.getId());
            exportTaskTriggerLogVo.setExportTaskCarLogCount(CollectionUtil.isEmpty(listByTaskId)?0:listByTaskId.size());
        }
        return JsonResponseUtil.succ(exportTaskTriggerLogVos, (int) exportTaskTriggerLogPage.getTotal(), pageIndex, pageSize);
    }

    @Override
    public List<ExportTaskTriggerLogVO> getByTaskId(Long taskId) {
        LambdaQueryWrapper<ExportTaskTriggerLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExportTaskTriggerLog::getTaskId, taskId);
        return BeanUtil.copyToList(baseMapper.selectList(wrapper), ExportTaskTriggerLogVO.class);
    }

}
