package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.device.service.VideoDataUsageRemindService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 *
 * 用户视频设备流量使用情况提醒
 *
 * @author lrk
 * @date 2025/6/3
 */
@Slf4j
@Component
@CustomJob(cron = "0 15 0 * * ?", jobStrategy = JobStrategy.SIMPLE)
public class VideoDataUsageRemindJob extends BaseSimpleJob {

    @Autowired
    private VideoDataUsageRemindService videoDataUsageRemindService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        log.info("开始执行用户视频流量使用情况站内消息提醒任务");
        long startTime = System.currentTimeMillis();
        videoDataUsageRemindService.remind();
        long endTime = System.currentTimeMillis();
        log.info("完成执行用户视频流量使用情况站内消息提醒任务, 耗时: {} ms", endTime - startTime);
    }
}
