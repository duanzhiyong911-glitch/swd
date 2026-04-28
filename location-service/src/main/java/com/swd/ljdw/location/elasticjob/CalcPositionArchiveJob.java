package com.swd.ljdw.location.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.location.elasticjob.handler.PositionJobHandler;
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
// 0 1 8 * * ?
//@CustomJob(cron="0 1 8 * * ?",
//        shardingTotalCount = 2,
//        shardingItemParameters="3=test_location_name16,4=test_location_name17",
//        jobStrategy = JobStrategy.SIMPLE)
@Slf4j
@CustomJob (cron = "${elasticJob.job.mileageArchive}", jobStrategy = JobStrategy.SIMPLE)
public class CalcPositionArchiveJob extends BaseSimpleJob {

    @Autowired
    private PositionJobHandler positionJobHandler;

    @Override
    protected void doExecute(ShardingContext var1) {
        try {
            long start = System.currentTimeMillis();
            positionJobHandler.calcPositionOverViewByDay();
            long end = System.currentTimeMillis();
            log.info(CharSequenceUtil.format("CalcPositionArchiveJob-运行统计 归档！耗时：{}毫秒", (end - start)));
        } catch (Exception e) {
            log.error("CalcPositionArchiveJob-运行统计 归档失败,报错:" + e);
        }
    }

//    @Override
//    public void execute(ShardingContext shardingContext) {
//        TraceIdUtils.setNewTrace(tracer);
//        long start = System.currentTimeMillis();
//        positionJobHandler.calcPositionOverViewByDay();
//        long end = System.currentTimeMillis();
//        log.info(CharSequenceUtil.format("定时任务004-运行统计 归档！耗时：{}毫秒",(end-start)));
//
//    }


}
