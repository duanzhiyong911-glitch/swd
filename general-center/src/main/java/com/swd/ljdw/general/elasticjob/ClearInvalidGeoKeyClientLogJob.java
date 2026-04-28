package com.swd.ljdw.general.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.general.service.GeoKeyClientLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2023/8/29
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 */1 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class ClearInvalidGeoKeyClientLogJob extends BaseSimpleJob {
    @Autowired
    private GeoKeyClientLogService geoKeyClientLogService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        geoKeyClientLogService.clearInvalid();
        long end = System.currentTimeMillis();
        log.info("清除无效geoKeyClientLog！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }
}
