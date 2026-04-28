package com.swd.ljdw.commons.sync.car.service.impl;

import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.sync.car.mapper.CarJoinMapper;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.sync.car.service.CarJoinService;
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
public class CarJoinServiceImpl implements CarJoinService {
    @Autowired
    private CarJoinMapper carJoinMapper;

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "carJoinTransactionManager")
    public void sync(SyncCarJoinMsg message) {
        List<CarJoin> insertList = message.getInsertList();
        List<CarJoin> updateList = message.getUpdateList();
        List<CarJoin> deleteList = message.getDeleteList();
        if (Boolean.TRUE.equals(message.getUpdateAll())) {
            carJoinMapper.truncateTable();
        }
        
        if (!CollectionUtils.isEmpty(insertList)) {
            batchProcess(insertList, carJoinMapper::insertBatch);
        }
        if (!CollectionUtils.isEmpty(updateList)) {
            batchProcess(updateList, carJoinMapper::updateBatch);
        }
        if (!CollectionUtils.isEmpty(deleteList)) {
            batchProcess(deleteList, carJoinMapper::deleteBatch);
        }
    }

    private void batchProcess(List<CarJoin> list, Consumer<List<CarJoin>> processor) {
        for (List<CarJoin> carJoins : Lists.partition(list, BatchLimitConstant.MAX_COUNT_500)) {
            processor.accept(carJoins);
        }
    }
}
