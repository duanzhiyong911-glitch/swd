//package com.swd.ljdw.device.elasticjob;
//
//import com.dangdang.ddframe.job.api.ShardingContext;
//import com.swd.ljdw.base.core.annotation.CustomJob;
//import com.swd.ljdw.base.core.service.BaseSimpleJob;
//import com.swd.ljdw.commons.constant.JobStrategy;
//import com.swd.ljdw.device.constant.CarServiceTimeScanConstant;
//import com.swd.ljdw.device.service.CarService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDateTime;
//import java.time.ZoneOffset;
//import java.time.temporal.ChronoUnit;
//
///**
// 版本回退
// * @author LSY
// * @since 2024/8/1
// */
//@Slf4j
//@Component
//@CustomJob(cron = CarServiceTimeScanConstant.JOB_CRON,
//        jobStrategy = JobStrategy.SIMPLE)
//public class CarServiceTimeScanJob extends BaseSimpleJob {
//    @Autowired
//    private CarService carService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long startTime = System.currentTimeMillis();
//        LocalDateTime localDateTime = LocalDateTime.now(ZoneOffset.UTC)
//                .plusMinutes(CarServiceTimeScanConstant.SCAN_INTERVAL_MIN)
//                .truncatedTo(ChronoUnit.SECONDS);
//        log.info("开始分发 {}(UTC) 之前版本到期的定时消息", localDateTime);
//        carService.sendDelayFallbackVersionMsgBefore(localDateTime);
//        long endTime = System.currentTimeMillis();
//        log.info("CarServiceTimeScanJob 版本到期的定时任务消息，耗时{}ms", endTime-startTime);
//    }
//}
