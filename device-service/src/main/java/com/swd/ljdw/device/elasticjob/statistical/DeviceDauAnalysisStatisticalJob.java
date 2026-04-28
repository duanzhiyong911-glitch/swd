package com.swd.ljdw.device.elasticjob.statistical;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.ManuallyJobType;
import com.swd.ljdw.device.entity.po.statistical.DeviceDayActiveStatistical;
import com.swd.ljdw.device.handler.ManuallyJobFactory;
import com.swd.ljdw.device.handler.ManuallyJobHandler;
import com.swd.ljdw.device.service.statistical.DeviceAnalysisStatisticalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * @description: 设备日活跃设备数量统计
 * @author: yanliang
 * @create: 2025-05-21 16:15
 *
 * 国内生产环境 每日23:30点触发执行日活跃设备统计
 * 海外生产环境 每日13：30执行
 * 具体以nacos配置为准
 **/

@Slf4j
@Component
@CustomJob (cron = "${elasticJob.job.mau.day}", jobStrategy = JobStrategy.SIMPLE)
public class DeviceDauAnalysisStatisticalJob extends BaseSimpleJob implements ManuallyJobHandler {

	@Resource
	private DeviceAnalysisStatisticalService analysisStatisticalService;

	@Override
	protected void doExecute (ShardingContext shardingContext) {

		log.info("设备Dau统计  日活设备统计数据归档定时任务开始!");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		dauAnalysisStatistical();
		stopWatch.stop();
		double durationInSeconds = stopWatch.getTotalTimeSeconds();
		log.info("设备Dau统计  日活设备统计数据归档定时任务结束! 耗时：{} 秒", durationInSeconds);

	}

	/**
	 * 日活跃设备统计
	 */
	private void dauAnalysisStatistical () {

		DateTime current    = DateUtil.date();
		DateTime beginOfDay = DateUtil.beginOfDay(current);
		String   todayBeginTime = DateTimeUtil.getUTCTime(beginOfDay);
		String   todayEndTime   = DateTimeUtil.getUTCTime(DateUtil.endOfDay(current));
		Integer  activeDevice   = analysisStatisticalService.summaryActiveDevice(todayBeginTime, todayEndTime);
		DeviceDayActiveStatistical dayActiveStatistical = analysisStatisticalService.getDuaStatisticalByDay(beginOfDay);
		if (Objects.isNull(dayActiveStatistical)) {
			dayActiveStatistical = new DeviceDayActiveStatistical();
		}else {
			dayActiveStatistical.setUpdateTime(new Date());
		}
		dayActiveStatistical.setDayActiveCount(activeDevice).setStatisticalDate(beginOfDay);
		analysisStatisticalService.saveDauAnalysisStatistical(dayActiveStatistical);
	}

	@Override
	public void manuallyTrigger (String extendField) {

		log.info("手动触发设备Dau统计  日活设备统计数据归档定时任务开始!");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();

		dauAnalysisStatistical();

		stopWatch.stop();
		double durationInSeconds = stopWatch.getTotalTimeSeconds();
		log.info("手动触发设备Dau统计  日活设备统计数据归档定时任务结束! 耗时：{} 秒", durationInSeconds);
	}

	@Override
	public void afterPropertiesSet () {
		ManuallyJobFactory.registerManuallyJob(ManuallyJobType.DAU.getJobType(), this);
	}
}
