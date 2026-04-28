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
@Slf4j
// 表已经被删除了
//@Component
//@CustomJob(cron = "0 15 */1 * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
public class OrderLogCopyClearJob extends BaseSimpleJob {
//    @Autowired
//    private OrderLogCopyClearJobHandler orderLogCopyClearJobHandler;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        Integer total = orderLogCopyClearJobHandler.clear();
//        long end = System.currentTimeMillis();
//        log.info("定时任务指令记录备份清理执行成功！清理{}条记录，耗时：{}毫秒", total, end-start);
    }
}
