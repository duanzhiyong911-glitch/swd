package com.swd.ljdw.location.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.location.service.fleet.impl.CarSpeedMileageArchiveJobHandler;
//import com.swd.ljdw.location.util.BaseSimpleJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 运行统计 归档
 * 每天8点1分触发一次，相对于0时区的0点1分
 * @author icxx
 * @version 1.0
 * @since 2022 -12-05 13:55:06
 */
@Component
//@CustomJob(cron="0 1 8 * * ?",
//        shardingTotalCount = 2,
//        shardingItemParameters="0=test_location_name14,1=test_location_name15",
//        jobStrategy = JobStrategy.SIMPLE)
@Slf4j
@CustomJob (cron = "${elasticJob.job.speedMileageArchive}", jobStrategy = JobStrategy.SIMPLE)
public class CarSpeedMileageArchiveJob extends BaseSimpleJob {

    @Autowired
    private CarSpeedMileageArchiveJobHandler carSpeedMileageArchiveJobHandler;

    @Override
    protected void doExecute(ShardingContext var1) {
        long start = System.currentTimeMillis();
        carSpeedMileageArchiveJobHandler.handleCarSpeedMileageArchive(null);
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("CarSpeedMileageArchiveJob 车队-速度与里程归档任务！耗时：{}毫秒",(end-start)));
    }

//    @Override
//    public void execute(ShardingContext shardingContext) {
//        TraceIdUtils.setNewTrace(tracer);
//        long start = System.currentTimeMillis();
//        carSpeedMileageArchiveJobHandler.handleCarSpeedMileageArchive(null);
//        long end = System.currentTimeMillis();
//        log.info(CharSequenceUtil.format("定时任务034-车队-速度与里程归档任务！耗时：{}毫秒",(end-start)));
//    }
}
