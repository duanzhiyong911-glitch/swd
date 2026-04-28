package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.api.feign.alarm.RemoteUserMsgPushRuleService;
import com.swd.ljdw.api.helper.MsgPushHelper;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.device.feign.UserMsgDigestService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.ExpireMsgService;
import com.swd.ljdw.device.service.ExpirePoolService;
import com.swd.ljdw.device.service.ExpireService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.StatisticsCarExpiredService;
import com.swd.ljdw.device.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description 统计用户车辆的到期状态
 * @Author ZCone
 * @Since 2023/8/7 19:41
 */
@Slf4j
@Component
@CustomJob(cron = "0 2 0 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class StatisticsCarExpiredJob extends BaseSimpleJob {

    @Autowired
    private RedisService redisService;
    @Autowired
    private CarService carService;
    @Autowired
    private UserService userService;
    @Autowired
    private ExpireService expireService;
    @Autowired
    private ExpirePoolService expirePoolService;
    @Autowired
    private ExpireMsgService expireMsgService;
    @Autowired
    private UserMsgDigestService userMsgDigestService;
    @Autowired
    private RemoteUserMsgPushRuleService remoteUserMsgPushRuleService;
    @Autowired(required = false)
    private MsgPushHelper msgPushHelper;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private StatisticsCarExpiredService statisticsCarExpiredService;


    @Override
    protected void doExecute(ShardingContext shardingContext) {
        log.info("开始统计用户车辆到期状态");
        long start = System.currentTimeMillis();
        statisticsCarExpiredService.statisticsCarExpired();
        long end = System.currentTimeMillis();
        log.info("统计用户车辆的到期状态！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }


}
