package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.device.service.CarWorkTimerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@CustomJob(cron = "0 */1 * * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class CarWorkTimerHandleJob extends BaseSimpleJob {

    @Autowired
    private CarWorkTimerService carWorkTimerService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        carWorkTimerService.carWorkTimerAdapt();
        long end = System.currentTimeMillis();
        log.info("定时任务033-处理车辆设备定时任务！耗时：{}毫秒",(end-start));
    }

}
