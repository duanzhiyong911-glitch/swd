package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.device.service.dataclean.SpeedingDetailsRecordJobHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author ch
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 10 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class SpeedingDetailsRecordDayJob extends BaseSimpleJob {

    @Autowired
    private SpeedingDetailsRecordJobHandler speedingDetailsRecordJobHandler;


    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        speedingDetailsRecordJobHandler.createSpeedDetailsAreArchivedJob();
        long end = System.currentTimeMillis();
        log.info("创建[超速报警详单归档任务]！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }


}
