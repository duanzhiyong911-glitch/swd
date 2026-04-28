package com.swd.ljdw.general.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.general.service.SentinelOpenapiUserCallService;
import com.swd.ljdw.general.service.impl.TaobaoApiJobHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * openapi用户日调用数量入库
 *
 * @version 1.0
 * @since 2023 -03-14 15:27:50
 */
@Component
@Slf4j
@CustomJob(cron = "59 59 23 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class SentinelUserCallInsertDBJob extends BaseSimpleJob {

    /**
     * The Taobao api job handler.
     */
    @Autowired
    private SentinelOpenapiUserCallService sentinelOpenapiUserCallService;
    
    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        sentinelOpenapiUserCallService.userCallNumToDB();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务9011-用户日调用数量入库！耗时：{}毫秒",(end-start)));

    }
}
