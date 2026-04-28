package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.device.handler.ActivateTimeCompensateHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2024/1/5
 * 每天7点1分触发一次，相对于0时区的0点1分
 */
@Slf4j
@Component
@RequiredArgsConstructor
@CustomJob(cron = "0 1 7 * * ?", jobStrategy = JobStrategy.SIMPLE)
public class ActivateTimeCompensateJob extends BaseSimpleJob {

    private final ActivateTimeCompensateHandler activateTimeCompensateHandler;

    @Override
    protected void doExecute(ShardingContext var1) {
        long start = System.currentTimeMillis();
        activateTimeCompensateHandler.activeTimeCompensate();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务-激活补偿任务执行完成-归档任务！耗时：{}毫秒", (end - start)));
    }
}
