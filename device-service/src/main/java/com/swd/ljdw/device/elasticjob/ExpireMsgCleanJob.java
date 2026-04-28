package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.mapper.core.ExpireMsgDao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * texpiremsg定时清理任务
 *
 * @author lrk
 * @date 2025/10/22
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 8 ? * TUE", jobStrategy = JobStrategy.SIMPLE)
public class ExpireMsgCleanJob extends BaseSimpleJob {

    @Autowired
    private ExpireMsgDao expireMsgDao;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        Date utcNowTimeDate = DateTimeUtil.getUTCNowTimeDate();
        Date oneMonthAgoDate = DateTimeUtil.addMonth(utcNowTimeDate, -1);
        String onMonthAgo = DateTimeUtil.dateTimeToString(oneMonthAgoDate, "yyyy-MM-dd HH:mm:ss");
        log.info("开始执行清理texpiremsg任务，createTime：[{}]", onMonthAgo);
        expireMsgDao.deleteByCreateTime(onMonthAgo);
        log.info("清理texpiremsg任务执行完成");
    }

}
