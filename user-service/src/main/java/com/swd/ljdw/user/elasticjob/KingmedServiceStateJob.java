package com.swd.ljdw.user.elasticjob;

import cn.hutool.core.date.DateUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.user.entity.pojo.AssetsDailyRecord;
import com.swd.ljdw.user.mapper.core.AssetsDailyRecordMapper;
import com.swd.ljdw.user.service.KingmedAssetsLocationService;
//import com.swd.ljdw.user.util.BaseSimpleJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

//2025年2月6日15:32:07，停掉

/**
 * @Description 金域医疗
 * @Author ZCone
 * @Since 2023/8/16 10:08
 */
//@Slf4j
//@Component
//@CustomJob(cron = "0 0 0 * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class KingmedServiceStateJob extends BaseSimpleJob {
//
//    @Autowired
//    private KingmedAssetsLocationService kingmedAssetsLocationService;
//    @Autowired
//    private AssetsDailyRecordMapper assetsDailyRecordDao;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        kingmedAssets();
//        long end = System.currentTimeMillis();
//        log.info("金域医疗！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
//    }
//
//    private void kingmedAssets() {
//        List<AssetsDailyRecord> recordList = assetsDailyRecordDao.getRecordList(DateUtil.formatDate(DateUtil.offsetDay(new Date(), -1)));
//        kingmedAssetsLocationService.insertDailyRecord(recordList);
//    }
//
//}
