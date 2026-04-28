package com.swd.ljdw.multimedia.service.impl;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceTaskCreateDto;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceTaskDelDto;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceTaskListDto;
import com.swd.ljdw.multimedia.entity.po.MergeVoiceTaskEntity;
import com.swd.ljdw.multimedia.enums.MergeVoiceTaskStateEnum;
import com.swd.ljdw.multimedia.mapper.core.MergeVoiceTaskMapper;
import com.swd.ljdw.multimedia.service.MergeVoiceTaskService;
import com.swd.ljdw.multimedia.service.mq.MQProducerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author ch
 * @since 2024-09-02
 */
@Service
@RequiredArgsConstructor
public class MergeVoiceTaskServiceImpl extends ServiceImpl<MergeVoiceTaskMapper, MergeVoiceTaskEntity> implements MergeVoiceTaskService {

    private final MQProducerService mqProducerService;

    @Override
    public boolean createTask(MergeVoiceTaskCreateDto params, User user) {
        Date utcDate = DateTimeUtil.getUTCDate();
        MergeVoiceTaskEntity mergeVoiceTask = new MergeVoiceTaskEntity();
        mergeVoiceTask.setImei(params.getImei())
                .setTaskName(params.getTaskName())
                .setUserId(user.getUserId())
                .setVoiceIds(JSON.toJSONString(params.getVoiceIds()))
                .setVoiceCount(params.getVoiceIds().size())
                .setCreateTime(utcDate)
                .setUpdateTime(utcDate)
                .setState(MergeVoiceTaskStateEnum.TO_BE_EXECUTED.getState());
        int insert = baseMapper.insert(mergeVoiceTask);

        mqProducerService.sendMergeVoiceTask(mergeVoiceTask);

        return insert > 0;
    }

    @Override
    public int hardDeleteById(Map<String, Object> params) {
        return baseMapper.hardDeleteById(params);
    }

    @Override
    public boolean del(MergeVoiceTaskDelDto params, User user) {
        LambdaUpdateWrapper<MergeVoiceTaskEntity> updateWrapper = Wrappers.lambdaUpdate(MergeVoiceTaskEntity.class);
        updateWrapper.set(MergeVoiceTaskEntity::getDelFlag, 1);
        updateWrapper.eq(MergeVoiceTaskEntity::getTaskId, params.getTaskId())
                .eq(MergeVoiceTaskEntity::getUserId, user.getUserId());
        int delete = baseMapper.delete(updateWrapper);
        return delete > 0;
    }

    @Override
    public boolean cancelAndDel(MergeVoiceTaskDelDto params, User user) {
        LambdaUpdateWrapper<MergeVoiceTaskEntity> updateWrapper = Wrappers.lambdaUpdate(MergeVoiceTaskEntity.class);
        updateWrapper.set(MergeVoiceTaskEntity::getState, MergeVoiceTaskStateEnum.CANCELED.getState())
                .set(MergeVoiceTaskEntity::getDelFlag, 1)
                .eq(MergeVoiceTaskEntity::getTaskId, params.getTaskId())
                .eq(MergeVoiceTaskEntity::getUserId, user.getUserId());
        int update = baseMapper.update(null, updateWrapper);
        return update > 0;
    }

    @Override
    public PageDTO<MergeVoiceTaskEntity> listByPage(MergeVoiceTaskListDto params, User user) {
        LambdaQueryWrapper<MergeVoiceTaskEntity> lambdaQueryWrapper = Wrappers.lambdaQuery(MergeVoiceTaskEntity.class);
        lambdaQueryWrapper.eq(MergeVoiceTaskEntity::getUserId, user.getUserId());
        if (!Objects.isNull(params.getState())) {
            lambdaQueryWrapper.eq(MergeVoiceTaskEntity::getState, params.getState());
        }
        if (!Objects.isNull(params.getStartTime())) {
            lambdaQueryWrapper.ge(MergeVoiceTaskEntity::getCreateTime, params.getStartTime());
        }
        if (!Objects.isNull(params.getEndTime())) {
            lambdaQueryWrapper.le(MergeVoiceTaskEntity::getCreateTime, params.getEndTime());
        }
        lambdaQueryWrapper.orderByDesc(MergeVoiceTaskEntity::getCreateTime);
        PageDTO<MergeVoiceTaskEntity> pageDTO = new PageDTO(params.getPageIndex(), params.getPageSize());
        PageDTO<MergeVoiceTaskEntity> page = baseMapper.selectPage(pageDTO, lambdaQueryWrapper);
        return page;
    }
}
