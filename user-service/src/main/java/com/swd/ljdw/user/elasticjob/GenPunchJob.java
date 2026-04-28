package com.swd.ljdw.user.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.mapper.core.BarCodeDao;
import com.swd.ljdw.user.mapper.core.PunchRecordDao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 体验账号-人员打卡
 *
 * @author lrk
 * @date 2025/4/27
 */
@Slf4j
@Component
@CustomJob(cron = "0 15 0 * * ?", jobStrategy = JobStrategy.SIMPLE)
public class GenPunchJob extends BaseSimpleJob {

    private static final Long PUNCH_RECORD_START_ID = 1304570L;
    private static final Long PUNCH_RECORD_END_ID = 1305569L;

    private static final Long DRIVER_PUNCH_START_ID = 7073556365800407041L;
    private static final Long DRIVER_PUNCH_END_ID = 7073556365800408040L;

    @Autowired
    private PunchRecordDao punchRecordDao;
    @Autowired
    private BarCodeDao barCodeDao;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        log.info("开始更新体验账号人员打卡、条码统计数据");
        long start = System.currentTimeMillis();
        String time = DateTimeUtil.addDays(-15);
        // 更新人员打卡时间
        punchRecordDao.updateExperienceAccountPunchRecord(time, PUNCH_RECORD_START_ID, PUNCH_RECORD_END_ID);
        punchRecordDao.updateExperienceAccountDriverPunchTime(time, DRIVER_PUNCH_START_ID, DRIVER_PUNCH_END_ID);
        // 更新条码统计
        barCodeDao.updateExperienceAccountTime(time);
        long end = System.currentTimeMillis();
        log.info("完成更新体验账号人员打卡、条码统计数据,耗时:[{}]", end - start);
    }

}
