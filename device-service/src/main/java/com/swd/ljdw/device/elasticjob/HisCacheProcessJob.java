package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.device.service.AccHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description 网关，pos,acc历史换出入库
 * @Author ZCone
 * @Since 2023/8/7 20:53
 */
@Slf4j
@Component
@CustomJob(cron = "0 */1 * * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class HisCacheProcessJob extends BaseSimpleJob {

    @Autowired
    private AccHistoryService accHistoryService;


    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        hisCacheProcess();
        long end = System.currentTimeMillis();
        log.info("网关，pos,acc历史换出入库！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    public void hisCacheProcess() {
        accHistoryService.accHisProcess();
    }



}
