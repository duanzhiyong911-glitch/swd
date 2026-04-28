package com.swd.ljdw.location.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.location.elasticjob.handler.GenPostitionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@CustomJob(cron = "0/10 * * * * ?", jobStrategy = JobStrategy.SIMPLE)
public class GenJcwlPositionJob extends BaseSimpleJob {

    @Autowired
    private GenPostitionHandler genPostitionHandler;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        try {
            genPostitionHandler.genJcwlPosition();
        } catch (Exception e) {
            log.error("JCWL造定位数据异常，caused by", e);
        }
    }
}
