package com.swd.ljdw.alarm.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.alarm.mapper.core.DrivingAlarmStatisticsMapper;
import com.swd.ljdw.alarm.service.GenEventCenterService;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 事件中心-体验账号-造数据
 *
 * @author lrk
 * @date 2025/4/17
 */
@Slf4j
@Component
@CustomJob(cron = "0 15 0 * * ?", jobStrategy = JobStrategy.SIMPLE)
public class GenEventCenterJob extends BaseSimpleJob {

    @Autowired
    private DrivingAlarmStatisticsMapper drivingAlarmStatisticsMapper;
    @Autowired
    private GenEventCenterService genEventCenterService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        log.info("开始执行体验账号事件中心、驾驶统计制造数据任务");
        long start = System.currentTimeMillis();
        genEventCenterService.gen();
        drivingAlarmStatisticsMapper.updateExperienceAccountTime();
        long end = System.currentTimeMillis();
        log.info("体验账号事件中心、驾驶统计制造数据任务执行成功,耗时:[{}]", end - start);
    }

}
