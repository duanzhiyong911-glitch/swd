package com.swd.ljdw.multimedia.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

//2025年2月6日15:24:25，国内停掉，国外保留。临时注释掉，后续需要做改造

/**
 * @author LSY
 * @since 2023/7/3
 */
//@Component
//@CustomJob(cron="0 0 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//@Slf4j
//public class DeleteVoiceDownloadTaskJob extends BaseSimpleJob {
//    @Autowired
//    private VoiceDownloadTaskJobHandler voiceDownloadTaskJobHandler;
//
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        voiceDownloadTaskJobHandler.deleteVoiceDownloadTask();
//    }
//}
