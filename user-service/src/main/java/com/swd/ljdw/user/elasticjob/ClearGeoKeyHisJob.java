package com.swd.ljdw.user.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.mapper.core.GeoKeyHisDao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description 清除Key的历史备份数据
 * @Author ZCone
 * @Since 2023/8/16 9:23
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 0 1 * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class ClearGeoKeyHisJob extends BaseSimpleJob {

    @Autowired
    private GeoKeyHisDao geoKeyHisDao;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        clearGeoKeyHis();
        long end = System.currentTimeMillis();
        log.info("清除Key的历史备份数据！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
    }

    /**
     * 清除Key的历史备份数据
     */
    private void clearGeoKeyHis() {
        String createTime = DateTimeUtil.getMonthsAgo(3);
        geoKeyHisDao.deleteExpired(createTime);
        log.info("tGeoKeyHis表清除"+createTime+"前的数据");
    }

}
