package com.swd.ljdw.general.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.general.service.impl.StatisticsExportTaskJobHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/11 9:46
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 5 1/1 * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class StatisticsDailyExportTaskJob extends BaseSimpleJob {

    @Autowired
    private StatisticsExportTaskJobHandler statisticsExportTaskJobHandler;


    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        statisticsExportTaskJobHandler.handleDailySta();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务026-统计报表导出，周期模式为日！耗时：{}毫秒",(end-start)));
    }

}
