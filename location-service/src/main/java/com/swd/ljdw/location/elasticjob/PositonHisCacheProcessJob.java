package com.swd.ljdw.location.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.location.elasticjob.handler.PositionHisCacheHandler;
//import com.swd.ljdw.location.util.BaseSimpleJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

//2025年2月6日15:35:46，与HisCacheProcessJob重复，停掉

/**
 * 网关，pos,acc历史换出入库
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -12-05 13:55:06
 */
@Component
@CustomJob(cron="0 1 8 * * ?",
//        shardingTotalCount = 2,
//        shardingItemParameters="0=test_location_name14,1=test_location_name15",
        jobStrategy = JobStrategy.SIMPLE)
@Slf4j
public class PositonHisCacheProcessJob extends BaseSimpleJob {

    @Autowired
    private PositionHisCacheHandler posHisProcess;

//    @Override
//    public void execute(ShardingContext shardingContext) {
//        TraceIdUtils.setNewTrace(tracer);
//        long start = System.currentTimeMillis();
//        posHisProcess.posHisProcess();
//        long end = System.currentTimeMillis();
//        log.info(CharSequenceUtil.format("定时任务016-网关，pos,acc历史换出入库！耗时：{}毫秒",(end-start)));
//    }

    @Override
    protected void doExecute(ShardingContext var1) {
        long start = System.currentTimeMillis();
        posHisProcess.posHisProcess();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("PositonHisCacheProcessJob-网关，pos,acc历史换出入库！耗时：{}毫秒",(end-start)));
    }
}
