package com.swd.ljdw.general.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.MaintainTableConstant;
import com.swd.ljdw.general.mapper.core.MaintainTableMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * @author LSY
 * @since 2023/8/29
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 0 1 */1 ?",
        jobStrategy = JobStrategy.SIMPLE)
public class MaintainLoginLogTableJob extends BaseSimpleJob {
    @Autowired
    private MaintainTableMapper maintainTableMapper;

    @Value("${maintain.table.login-log.invalid-month-value}")
    private Integer invalidMonthValue;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        LocalDate now = LocalDate.now();
        String curMonthStr = DateTimeUtil.YYYYMM_FORMATTER.format(now);
        LocalDate nextMonth = now.plusMonths(1);
        String nextMonthStr = DateTimeUtil.YYYYMM_FORMATTER.format(nextMonth);
        LocalDate invalidMonth = now.minusMonths(invalidMonthValue);
        String invalidMonthStr = DateTimeUtil.YYYYMM_FORMATTER.format(invalidMonth);
        String dropTableName = MaintainTableConstant.LOGIN_LOG_PREFIX + invalidMonthStr;
        maintainTableMapper.dropTable(dropTableName);
        String newTableName = MaintainTableConstant.LOGIN_LOG_PREFIX + nextMonthStr;
        String oldTableName = MaintainTableConstant.LOGIN_LOG_PREFIX + curMonthStr;
        maintainTableMapper.createTableLike(newTableName, oldTableName);
        log.info("维护tloginlog表！dropTableName: {}, newTableName:{}, oldTableName: {}", dropTableName, newTableName, oldTableName);
    }
}
