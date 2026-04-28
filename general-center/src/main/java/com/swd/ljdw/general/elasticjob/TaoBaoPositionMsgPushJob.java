package com.swd.ljdw.general.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.general.service.impl.TaobaoApiJobHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 淘宝api推送信息
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -03-14 15:27:50
 */
@Component
@Slf4j
@CustomJob(cron = "0 0/5 * * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class TaoBaoPositionMsgPushJob extends BaseSimpleJob {

    /**
     * The Taobao api job handler.
     */
    @Autowired
    private TaobaoApiJobHandler taobaoApiJobHandler;
    
    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        taobaoApiJobHandler.pushTaoBaoPositionMsg();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务901-淘宝api推送信息！耗时：{}毫秒",(end-start)));

    }
}
