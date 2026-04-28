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
 * @Since 2023/7/11 9:47
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 2 ? * MON",
        jobStrategy = JobStrategy.SIMPLE)
public class StatisticsWeeklyExportTaskJob extends BaseSimpleJob {

    @Autowired
    private StatisticsExportTaskJobHandler statisticsExportTaskJobHandler;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        statisticsExportTaskJobHandler.handleMonthlySta();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务028-统计报表导出，周期模式为月！耗时：{}毫秒",(end-start)));
    }

}
