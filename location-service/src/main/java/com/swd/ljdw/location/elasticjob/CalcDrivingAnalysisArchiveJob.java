package com.swd.ljdw.location.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.location.elasticjob.handler.PositionJobHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 驾驶行为分析
 * 建议每天9点中执行（UTC 1点）
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -12-05 13:55:06
 */
@Component
// 0 1 9 * * ?
@CustomJob(cron="0 1 9 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
@Slf4j
public class CalcDrivingAnalysisArchiveJob extends BaseSimpleJob {

    @Autowired
    private PositionJobHandler positionJobHandler;

    @Override
    protected void doExecute(ShardingContext var1){
        long start = System.currentTimeMillis();
        positionJobHandler.calcDrivingAnalysisArchive(null);
        long end = System.currentTimeMillis();
        log.info("CalcDrivingAnalysisArchiveJob-驾驶行为分析！耗时：{}毫秒",(end-start));
    };
}
