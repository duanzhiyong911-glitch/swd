package com.swd.ljdw.function.pack.elasticjob;


import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.service.ClientSystemMessageService;
import com.swd.ljdw.function.pack.service.feign.ClientCarService;
import com.swd.ljdw.function.pack.util.RedissonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

//2025年2月6日15:42:45，C端定时任务，停掉

//@Component
//@Slf4j
//@ConditionalOnProperty(value = "SystemMessage.enable",havingValue = "open",matchIfMissing = false)
//@CustomJob(cron = "0 0 3 * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class SystemMessageJob extends BaseSimpleJob {
//
//    @Autowired
//    ClientSystemMessageService clientSystemMessageService;
//    @Autowired
//    ClientCarService clientCarService;
//    @Autowired
//    private RedissonUtils redissonUtils;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        systemMessageJob();
//        long end = System.currentTimeMillis();
//        log.info("C端国际版系统消息-过期提醒扫描！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
//    }
//
//    public void systemMessageJob() {
//        try{
//            Boolean lock = redissonUtils.tryLockWithoutDog(RedisConstant.SYSTEM_MESSAGE_LOCK, 3600);
//            if (!lock){
//                return;
//            }
//            log.info("系统消息====过期提醒扫描开始==================");
//            String utcDate = DateTimeUtil.getUTCNowTime();
//            clientCarService.selectCarService(utcDate);
//            log.info("系统消息====过期提醒扫描结束==================");
//        }catch (Exception e){
//            log.info("系统消息过期提醒异常：{}",e);
//        }finally {
//
//        }
//
//    }
//
//
//}
