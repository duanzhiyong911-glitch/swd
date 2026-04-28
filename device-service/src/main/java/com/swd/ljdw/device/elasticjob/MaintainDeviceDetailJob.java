package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.device.service.IMaintainDeviceDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

//@Slf4j
//@Component
//@CustomJob(cron = "0 0/5 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class MaintainDeviceDetailJob extends BaseSimpleJob {
//
//    @Autowired
//    private IMaintainDeviceDetailService iMaintainDeviceDetailService;
//
//    @Autowired
//    private RedisTemplate<String, String> redisTemplate;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        job();
//        long end = System.currentTimeMillis();
//        log.info("运维-设备详情更新client库相关字段！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
//    }
//
//    @Transactional(rollbackFor = Exception.class)
//    public void job() {
//        try {
//            // redis添加缓存如果不存在，避免项目多节点同时执行
//            Boolean success = redisTemplate.opsForValue()
//                    .setIfAbsent(RedisConstant.DEVICE_DETAIL_CLIENT, "设备详情Client更新字段中", 60, TimeUnit.SECONDS);
//            if (Boolean.TRUE.equals(success)) {
//                log.info("======运维-设备详情更新client库相关字段==开始===");
//                // c端的5分钟执行一次，查询前20分钟的
//                DateTime minuteAgoUTC = DateUtil.offsetMinute(DateTimeUtil.getUTCDate(), -20);
//                iMaintainDeviceDetailService.handleAndUpdate(DateUtil.formatDateTime(minuteAgoUTC));
//                log.info("======运维-设备详情更新client库相关字段==结束===");
//            }
//        } catch (Exception e) {
//            log.error("运维-设备详情更新client库字段任务执行出错：" + e.getMessage(), e);
//        } finally {
//            redisTemplate.delete(RedisConstant.DEVICE_DETAIL_CLIENT);
//        }
//    }
//
//}
