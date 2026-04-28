package com.swd.ljdw.alarm.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.alarm.mapper.core.*;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.util.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 体验账号-充电统计
 *
 * @author lrk
 * @date 2025/4/27
 */
@Slf4j
@Component
@CustomJob(cron = "0 15 0 * * ?", jobStrategy = JobStrategy.SIMPLE)
public class GenCarPowerStatJob extends BaseSimpleJob {

    private static final String R58L_IMEI_PREFIX = "96933000982030";

    private static final Long CAR_FENCE_ALARM_START_ID = 19377600L;
    private static final Long CAR_FENCE_ALARM_END_ID = 19378599L;
    private static final Long CAR_IN_OUT_FENCE_ALARM_START_ID = 11885417L;
    private static final Long CAR_IN_OUT_FENCE_ALARM_END_ID = 11894247L;
    private static final Long PATH_PLAN_ALARM_SWITCH_START_ID = 500L;
    private static final Long PATH_PLAN_ALARM_SWITCH_END_ID = 1499L;

    @Autowired
    private CarFenceAlarmMapper carFenceAlarmMapper;
    @Autowired
    private CarPowerStatisticsMapper carPowerStatisticsMapper;
    @Autowired
    private CarInOutFenceAlarmMapper carInOutFenceAlarmMapper;
    @Autowired
    private PathPlanAlarmSwitchMapper pathPlanAlarmSwitchMapper;
    @Autowired
    private MachineAlarmMapper machineAlarmMapper;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        log.info("开始更新体验账号充电统计、围栏告警、线路告警数据");
        long start = System.currentTimeMillis();
        String time = DateTimeUtil.addDays(-15);
        // 更新充电统计
        carPowerStatisticsMapper.updateExperienceAccountStatTime(time, R58L_IMEI_PREFIX);
        // 更新围栏告警 tcarfencealarm
        carFenceAlarmMapper.updateExperienceAccountAlarmTime(time, CAR_FENCE_ALARM_START_ID, CAR_FENCE_ALARM_END_ID);
        // 更新出入围栏告警 tcarinoutfencealarm
        carInOutFenceAlarmMapper.updateExperienceAccountTime(CAR_IN_OUT_FENCE_ALARM_START_ID, CAR_IN_OUT_FENCE_ALARM_END_ID);
        // 更新线路告警
        pathPlanAlarmSwitchMapper.updateExperienceAccountTime(time, PATH_PLAN_ALARM_SWITCH_START_ID, PATH_PLAN_ALARM_SWITCH_END_ID);
        List<Long> carIds = pathPlanAlarmSwitchMapper.queryExperienceAccountCarId(PATH_PLAN_ALARM_SWITCH_START_ID, PATH_PLAN_ALARM_SWITCH_END_ID);
        machineAlarmMapper.updateExperienceAccountPathPlanAlarm(time, carIds);
        long end = System.currentTimeMillis();
        log.info("完成更新体验账号充电统计、围栏告警、线路告警数据,耗时:[{}]", end - start);
    }

}
