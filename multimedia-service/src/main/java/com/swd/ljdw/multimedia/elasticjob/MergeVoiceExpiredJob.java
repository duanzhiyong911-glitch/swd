package com.swd.ljdw.multimedia.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

//2025年2月6日15:33:12，英国OBD，停掉

/**
 * @author ch
 * @description 录音合并定时任务
 * @create 2024-05-31 16:52
 **/
@Slf4j
@Component
@CustomJob(cron = "0 0 0 * * ?", jobStrategy = JobStrategy.SIMPLE)
public class MergeVoiceExpiredJob extends BaseSimpleJob {

    private static final String PROFILE_INTERNAL = "internal";

    @Value("${spring.profiles.active}")
    private String profile;

    @Autowired
    private MergeVoiceJobHandler mergeVoiceJobHandler;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        if (profile.contains(PROFILE_INTERNAL)) {
            log.info("国内设备，不上传录音");
            return;
        }
        long start = System.currentTimeMillis();
        mergeVoiceJobHandler.voiceExpiredProcess();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务 合并录音文件 自动过期任务！耗时：{}毫秒", (end - start)));
    }
}
