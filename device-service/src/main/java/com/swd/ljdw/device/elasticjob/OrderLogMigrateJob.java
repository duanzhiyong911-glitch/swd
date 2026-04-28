package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.base.core.annotation.CustomJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2024/1/5
 */
//@Slf4j
//@Component
//@CustomJob(cron = "0 45 */1 * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class OrderLogMigrateJob extends BaseSimpleJob {
//    @Autowired
//    private OrderLogMigrateJobHandler orderLogMigrateJobHandler;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        orderLogMigrateJobHandler.orderLogMigrate();
//        long end = System.currentTimeMillis();
//        log.info("定时任务迁移指令记录执行成功！耗时：{}毫秒", end-start);
//    }
//}
