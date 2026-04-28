package com.swd.ljdw.multimedia.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceLogDto;
import com.swd.ljdw.multimedia.entity.po.VoiceMergeLog;
import com.swd.ljdw.multimedia.mapper.core.VoiceMergeLogDao;
import com.swd.ljdw.multimedia.service.VoiceMergeLogService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author ch
 * @since 2024-10-12
 */
@Service
public class VoiceMergeLogServiceImpl extends ServiceImpl<VoiceMergeLogDao, VoiceMergeLog> implements VoiceMergeLogService {
    @Override
    public List<VoiceMergeLog> list(MergeVoiceLogDto params) {
        LambdaQueryWrapper<VoiceMergeLog> queryWrapper = Wrappers.lambdaQuery(VoiceMergeLog.class);
        queryWrapper.eq(VoiceMergeLog::getSessionId, params.getSessionId())
                .eq(VoiceMergeLog::getVoiceId, params.getVoiceId());
        List<VoiceMergeLog> voiceMergeLogs = baseMapper.selectList(queryWrapper);
        return voiceMergeLogs;
    }
}
