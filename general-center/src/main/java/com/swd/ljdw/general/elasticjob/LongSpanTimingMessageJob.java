package com.swd.ljdw.general.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.general.constant.LongSpanTimingMessageConstant;
import com.swd.ljdw.general.service.LongSpanTimingMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * @author LSY
 * @since 2024/8/1
 */
@Slf4j
@Component
@CustomJob(cron = LongSpanTimingMessageConstant.JOB_CRON,
            jobStrategy = JobStrategy.SIMPLE)
public class LongSpanTimingMessageJob extends BaseSimpleJob {
    @Autowired
    private LongSpanTimingMessageService longSpanTimingMessageService;

    @Override
    public void doExecute(ShardingContext shardingContext) {
        LocalDateTime localDateTime = LocalDateTime.now(ZoneOffset.UTC).plusMinutes(LongSpanTimingMessageConstant.SCAN_INTERVAL_MIN);
        log.info("{} 开始分发 {}(UTC) 之前的定时消息", this.getClass().getSimpleName(), localDateTime);
        longSpanTimingMessageService.dispatchBefore(localDateTime);
        log.info("{} 分发 {}(UTC) 之前的定时消息完成", this.getClass().getSimpleName(), localDateTime);
    }
}
