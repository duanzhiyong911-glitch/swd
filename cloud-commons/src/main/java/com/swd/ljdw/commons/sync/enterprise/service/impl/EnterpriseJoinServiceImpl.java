package com.swd.ljdw.commons.sync.enterprise.service.impl;

import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.commons.pojo.sync.SyncEnterpriseJoinMsg;
import com.swd.ljdw.commons.sync.enterprise.mapper.EnterpriseJoinMapper;
import com.swd.ljdw.commons.sync.enterprise.service.EnterpriseJoinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.function.Consumer;

/**
 * @author LSY
 * @since 2024/12/30
 */
@Service
public class EnterpriseJoinServiceImpl implements EnterpriseJoinService {
    @Autowired
    private EnterpriseJoinMapper enterpriseJoinMapper;

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "enterpriseJoinTransactionManager")
    public void sync(SyncEnterpriseJoinMsg message) {
        List<EnterpriseJoin> insertList = message.getInsertList();
        List<EnterpriseJoin> updateList = message.getUpdateList();
        List<EnterpriseJoin> deleteList = message.getDeleteList();
        if (Boolean.TRUE.equals(message.getUpdateAll())) {
            enterpriseJoinMapper.truncateTable();
        }
        if (!CollectionUtils.isEmpty(insertList)) {
            batchProcess(insertList, enterpriseJoinMapper::insertBatch);
        }
        if (!CollectionUtils.isEmpty(updateList)) {
            batchProcess(updateList, enterpriseJoinMapper::updateBatch);
        }
        if (!CollectionUtils.isEmpty(deleteList)) {
            batchProcess(deleteList, enterpriseJoinMapper::deleteBatch);
        }
    }

    private void batchProcess(List<EnterpriseJoin> list, Consumer<List<EnterpriseJoin>> processor) {
        for (List<EnterpriseJoin> enterpriseJoins : Lists.partition(list, BatchLimitConstant.MAX_COUNT_500)) {
            processor.accept(enterpriseJoins);
        }
    }

    @Override
    public String getParentLinkByEntId(Long entId) {
        return enterpriseJoinMapper.getParentLinkByEntId(entId);
    }
}
