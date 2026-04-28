package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.device.service.VideoDataPaidRolloverService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 用户视频设备流量月统计生成
 * <p>
 * 每月初对视频设备的上月剩余付费流量进行流转
 *
 * @author lrk
 * @date 2025/6/3
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 0 1 * ? *", jobStrategy = JobStrategy.SIMPLE)
public class VideoDataPaidRolloverJob extends BaseSimpleJob {

    @Autowired
    private VideoDataPaidRolloverService videoDataPaidRolloverService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        log.info("开始流转用户上月剩余可用付费流量");
        long startTime = System.currentTimeMillis();
        videoDataPaidRolloverService.generate();
        long endTime = System.currentTimeMillis();
        log.info("完成开始流转用户上月剩余可用付费流量, 耗时: {} ms", endTime - startTime);
    }
}
