package com.swd.ljdw.location.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.location.elasticjob.handler.PositionHisCacheHandler;
import com.swd.ljdw.location.service.fleet.impl.CarStatusStatisticsJobHandler;
//import com.swd.ljdw.location.util.BaseSimpleJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 网关，pos,acc历史换出入库
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -12-05 13:55:06
 */
@Component
@CustomJob(cron="0 1 2 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
@Slf4j
public class CarStatusStatisticsJob extends BaseSimpleJob {

    @Autowired
    private CarStatusStatisticsJobHandler carStatusStatisticsJobHandler;


    @Override
    protected void doExecute(ShardingContext var1) {
        long start = System.currentTimeMillis();
        carStatusStatisticsJobHandler.stateStatisticsTask();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务034-车队-状态统计归档任务！耗时：{}毫秒", (end - start)));
        carStatusStatisticsJobHandler.deleteStatusStaData();
        log.info(CharSequenceUtil.format("定时任务034-车队-删除超过一个月的数据！"));
    }
}
