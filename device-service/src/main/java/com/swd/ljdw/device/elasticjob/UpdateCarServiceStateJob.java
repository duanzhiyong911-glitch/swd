package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.device.service.CarService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description 同步设备到期数据
 * @Author ZCone
 * @Since 2023/8/4 11:56
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 0 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class UpdateCarServiceStateJob extends BaseSimpleJob {

    @Autowired
    private CarService carService;
    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        updateCarServiceState();
        long end = System.currentTimeMillis();
        log.info("同步设备到期数据！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    /**
     * 同步设备到期数据
     */
    private void updateCarServiceState() {
        Long lastCarId;
        List<Long> carIdList = new ArrayList<>(BatchLimitConstant.MAX_COUNT_1000);
        do {
            lastCarId = CollectionUtils.lastElement(carIdList);
            carIdList = carService.getExpireAfterCarId(lastCarId, BatchLimitConstant.MAX_COUNT_1000);
            if (!CollectionUtils.isEmpty(carIdList)) {
                carService.updateServiceStateBatch(carIdList);
            }
        } while (!CollectionUtils.isEmpty(carIdList));
    }

}
