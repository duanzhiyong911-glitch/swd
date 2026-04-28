package com.swd.ljdw.user.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.user.service.GeoKeyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description 库存量重置，周期模式为天
 * @Author ZCone
 * @Since 2023/8/15 20:57
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 8 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class ResetGeoKeyByDayJob extends BaseSimpleJob {

    @Autowired
    private GeoKeyService geoKeyService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        geoKeyService.resetGeoKeyByPeriodMaintain(1);
        long end = System.currentTimeMillis();
        log.info("库存量重置，周期模式为天！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
    }

}
