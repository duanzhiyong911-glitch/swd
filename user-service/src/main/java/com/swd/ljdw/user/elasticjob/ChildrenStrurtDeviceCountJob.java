package com.swd.ljdw.user.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.user.service.EnterpriseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description 组织树定时任务统计，每小时执行一次
 *
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 */1 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class ChildrenStrurtDeviceCountJob extends BaseSimpleJob {

    @Autowired
    private EnterpriseService enterpriseService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        enterpriseService.countAllChildrenDeviceByEntId(1L, null, true);
        long end = System.currentTimeMillis();
        log.info("组织树定时任务统计！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
    }

}
