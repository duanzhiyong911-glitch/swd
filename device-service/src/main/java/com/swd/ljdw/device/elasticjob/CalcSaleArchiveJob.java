package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.service.SaleArchiveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2024/1/5
 */
@Slf4j
@Component
@CustomJob(cron = "0 20 16 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class CalcSaleArchiveJob extends BaseSimpleJob {
    @Autowired
    private CarArchiveJobHandler carArchiveJobHandler;
    @Autowired
    private SaleArchiveService saleArchiveService;

    @Override
    protected void doExecute(ShardingContext var1) {
        long start = System.currentTimeMillis();
        carArchiveJobHandler.calcSaleArchiveByDay();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务005-设备日销售统计-归档任务！耗时：{}毫秒",(end-start)));
        String nowTime = DateTimeUtil.getNowTime();
        String beforeDate = DateTimeUtil.addYear(nowTime, -1);
        saleArchiveService.deleteByTime(beforeDate);
        log.info("定时任务-设备日销售统计-清理任务完成！");
    }
}
