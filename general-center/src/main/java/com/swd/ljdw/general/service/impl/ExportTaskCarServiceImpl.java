package com.swd.ljdw.general.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.entity.pojo.ExportTaskCarVO;
import com.swd.ljdw.general.mapper.core.ExportTaskCarMapper;
import com.swd.ljdw.general.service.ExportTaskCarService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/1 15:42
 */
@Service
public class ExportTaskCarServiceImpl extends ServiceImpl<ExportTaskCarMapper, ExportTaskCar> implements ExportTaskCarService {

    @Override
    public JsonResult<List<ExportTaskCarVO>> getExportTaskCarList(Long taskId, Integer pageIndex, Integer pageSize) {
        Page<ExportTaskCar> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<ExportTaskCar> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExportTaskCar::getTaskId, taskId);
        Page<ExportTaskCar> exportTaskCarPage = baseMapper.selectPage(page, wrapper);
        return JsonResponseUtil.succ(BeanUtil.copyToList(exportTaskCarPage.getRecords(), ExportTaskCarVO.class), (int) exportTaskCarPage.getTotal(),
                pageIndex, pageSize);
    }

    @Override
    public Integer getCountByTaskId(Long taskId) {
        LambdaQueryWrapper<ExportTaskCar> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExportTaskCar::getTaskId, taskId);
        return baseMapper.selectCount(wrapper).intValue();
    }

    @Override
    public List<ExportTaskCar> getListByTaskId(Long taskId) {
        LambdaQueryWrapper<ExportTaskCar> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExportTaskCar::getTaskId, taskId);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        LambdaQueryWrapper<ExportTaskCar> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExportTaskCar::getTaskId, taskId);
        baseMapper.delete(wrapper);
    }

    @Override
    public void deleteByTaskIdAndImeiList(Long taskId, List<String> imeiList) {
        LambdaQueryWrapper<ExportTaskCar> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExportTaskCar::getTaskId, taskId);
        wrapper.in(ExportTaskCar::getImei, imeiList);
        baseMapper.delete(wrapper);
    }

}
