package com.swd.ljdw.multimedia.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@CustomJob(cron = "0/30 * * * * ?",
        jobStrategy = JobStrategy.SIMPLE)
@Slf4j
public class AutoDealVoiceMessageResultJob extends BaseSimpleJob {

    private static final String PROFILE_INTERNAL = "internal";

    @Value("${spring.profiles.active}")
    private String profile;

    @Autowired
    private AutoDealVoiceMessageResultJobHandler voiceMessageResultJobHandler;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        try {
            if (profile.contains(PROFILE_INTERNAL)) {
                log.info("国内设备，不上传录音");
                return;
            }
            voiceMessageResultJobHandler.dealVoiceMessageResult();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
