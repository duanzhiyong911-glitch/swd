package com.swd.ljdw.alarm.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.alarm.service.VideoAlarmToastService;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 事件中心-报警弹窗数据清理任务
 * @author: 20438
 * @date: 2025/9/22 18:09
 */

@Slf4j
@Component
@CustomJob(cron = "0 8 0 * * ?", jobStrategy = JobStrategy.SIMPLE)
public class VideoAlarmToastCleanJob extends BaseSimpleJob {

    @Autowired
    private VideoAlarmToastService videoAlarmToastService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        log.info("开始执行报警弹窗数据清理任务");
        long start = System.currentTimeMillis();
        videoAlarmToastService.delByAlarmTime();
        long end = System.currentTimeMillis();
        log.info("报警弹窗数据清理任务执行成功,耗时:[{}]", end - start);
    }

}
