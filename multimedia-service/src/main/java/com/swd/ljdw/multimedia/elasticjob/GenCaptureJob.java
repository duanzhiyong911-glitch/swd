package com.swd.ljdw.multimedia.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.mapper.core.AttachmentBatchMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 体验账号-抓拍
 *
 * @author lrk
 * @date 2025/4/27
 */
@Slf4j
@Component
@CustomJob(cron = "0 15 0 * * ?", jobStrategy = JobStrategy.SIMPLE)
public class GenCaptureJob extends BaseSimpleJob {

    private static final List<String> CAPTURE_ATTACHMENT_BATCH_ID = Lists.newArrayList();

    static {
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810101");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810102");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810201");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810202");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810301");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810302");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810401");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810402");
    }

    @Autowired
    private AttachmentBatchMapper attachmentBatchMapper;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        log.info("开始更新体验账号抓拍统计抓拍附件时间");
        long start = System.currentTimeMillis();
        attachmentBatchMapper.updateExperienceAccountCaptureCreateTime(DateTimeUtil.addDays(-3), CAPTURE_ATTACHMENT_BATCH_ID);
        long end = System.currentTimeMillis();
        log.info("完成更新体验账号抓拍统计抓拍附件时间,耗时:[{}]", end - start);
    }

}
