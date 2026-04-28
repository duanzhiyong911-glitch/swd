package com.swd.ljdw.location.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.location.elasticjob.handler.GenPostitionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
* @Description GenPositionJob
* @Author wangyi
* @Date 2024-12-12
*/
@Component
@CustomJob(cron="0/10 * * * * ?", jobStrategy = JobStrategy.SIMPLE)
@Slf4j
public class GenPositionJob extends BaseSimpleJob {

    @Autowired
    private GenPostitionHandler genPostitionHandler;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        log.info("定时推送体验账号位置任务开始执行");
        long start = System.currentTimeMillis();
        genPostitionHandler.genPositionTask();
        long end = System.currentTimeMillis();
        log.info("定时推送体验账号位置任务执行结束,总耗时:{}ms", end - start);
    }
}
