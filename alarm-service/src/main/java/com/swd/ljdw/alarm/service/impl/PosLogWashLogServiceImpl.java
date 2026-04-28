package com.swd.ljdw.alarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.swd.ljdw.alarm.entity.po.PosLogWashLog;
import com.swd.ljdw.alarm.mapper.core.PosLogWashLogMapper;
import com.swd.ljdw.alarm.service.PosLogWashLogService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.StringUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * POS日志清洗记录Service实现类
 *
 * @author AI Assistant
 * 2025年1月20日
 */
@Service
public class PosLogWashLogServiceImpl implements PosLogWashLogService {

    @Autowired
    private PosLogWashLogMapper posLogWashLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(PosLogWashLog posLogWashLog) {

        LambdaUpdateWrapper<PosLogWashLog> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PosLogWashLog::getId, posLogWashLog.getId())
                .set(PosLogWashLog::getStatus, posLogWashLog.getStatus())
                .set(PosLogWashLog::getUpdateTime, DateTimeUtil.getUTCNowTime());

        if (Objects.nonNull(posLogWashLog.getInsertPosCount()) && posLogWashLog.getInsertPosCount() > 0){
            updateWrapper.set(PosLogWashLog::getInsertPosCount, posLogWashLog.getInsertPosCount());
        }
        if (StringUtil.isNotBlank((posLogWashLog.getLastPosPointdt()))){
            updateWrapper.set(PosLogWashLog::getLastPosPointdt, posLogWashLog.getLastPosPointdt());
        }
        return posLogWashLogMapper.update(null, updateWrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        if (CollectionUtils.isEmpty(ids)) {
            return true;
        }
        String currentTime = DateTimeUtil.getUTCNowTime();
        posLogWashLogMapper.batchUpdateStatus(ids, status, currentTime);
        return true;
    }

    @Override
    public List<PosLogWashLog> getPendingRecordsAfterId(Long lastId, int limit) {
        return posLogWashLogMapper.getPendingRecordsAfterId(lastId, limit);
    }

    @Override
    public List<PosLogWashLog> getPendingRecordsByBatch(Integer batchNum, Integer batchSize) {
        // 计算偏移量：批次号从1开始，偏移量 = (batchNum - 1) * batchSize
        Integer offset = (batchNum - 1) * batchSize;
        return posLogWashLogMapper.getPendingRecordsByBatch(offset, batchSize);
    }

}
