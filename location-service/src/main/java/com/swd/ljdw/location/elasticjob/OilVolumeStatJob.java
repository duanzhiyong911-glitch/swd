package com.swd.ljdw.location.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.location.elasticjob.handler.OilVolumeStatFilingJobHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description OilVolumeStatJob 油量归档，每日凌晨1点执行（UTC）
 * @Author wangyi
 * @Date 2024-11-02
 */
@Slf4j
//@CustomJob(cron="0 0 9 * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
@Component
@CustomJob (cron = "${elasticJob.job.volumeStatArchive}", jobStrategy = JobStrategy.SIMPLE)
public class OilVolumeStatJob extends BaseSimpleJob {
    
    @Autowired
    private OilVolumeStatFilingJobHandler oilVolumeStatFilingJobHandler;
    
    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        oilVolumeStatFilingJobHandler.oilVolumeStatTask();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务-油量统计数据归档！耗时：{}毫秒",(end-start)));
    }
}
