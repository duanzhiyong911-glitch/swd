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
import com.swd.ljdw.device.entity.po.statistical.DeviceWeekActiveStatistical;
import com.swd.ljdw.device.handler.ManuallyJobFactory;
import com.swd.ljdw.device.handler.ManuallyJobHandler;
import com.swd.ljdw.device.service.statistical.DeviceAnalysisStatisticalService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * @description: 设备周活跃统计
 * @author: yanliang
 * @create: 2025-05-21 16:41
 *
 * 国内生产环境 每个自然周最后一天23:20点触发执行日活跃设备统计
 * 海外生产环境 每日国外10点执行一次，再由代码判断决定是否统计逻辑是否触发
 * 具体以nacos配置为准
 **/

@Slf4j
@Component
@CustomJob (cron = "${elasticJob.job.mau.week}", jobStrategy = JobStrategy.SIMPLE)
public class DeviceWauAnalysisStatisticalJob extends BaseSimpleJob implements ManuallyJobHandler {

	@Resource
	private DeviceAnalysisStatisticalService analysisStatisticalService;
	@Override
	protected void doExecute (ShardingContext shardingContext) {

		String jobParameter = shardingContext.getJobParameter();
		DateTime current = DateUtil.date();
		if (StringUtils.isNotBlank(jobParameter)) {
			log.info("设备Wau统计 job参数{}", jobParameter);
			current = DateUtil.parseDate(jobParameter);
		}

		log.info("设备Wau统计  设备统计数据归档定时任务开始!");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();

		if (! isTrigger(current)) {
			log.info("设备Wau统计 不满足执行条件");
			return;
		}
		wauAnalysisStatistical(current);

		stopWatch.stop();
		double durationInSeconds = stopWatch.getTotalTimeSeconds();
		log.info("设备Wau统计  设备统计数据归档定时任务结束! 耗时：{} 秒", durationInSeconds);
	}

	public void wauAnalysisStatistical (DateTime current) {
		//当前日期处于第几周
		int      weekCount     = DateUtil.weekOfMonth(current);
		DateTime weekBeginDate = DateUtil.beginOfWeek(current);
		DateTime weekEndDate   = DateUtil.endOfWeek(current);
		// 如果本周是当月的第一周，且开始时间跨月，则调整开始时间为当月第一天
		if (weekCount == 1 && weekBeginDate.month() != current.month()) {
			weekBeginDate = DateUtil.beginOfMonth(current);
		}
		// 如果本周是当月的最后一周，且结束时间跨月，则调整结束时间为当月最后一天
		if (isLastWeekOfMonth(current)) {
			weekEndDate = DateUtil.endOfMonth(current);
		}
		String  weekBeginDateTime = DateTimeUtil.getUTCTime(weekBeginDate);
		String  weekEndDateTime   = DateTimeUtil.getUTCTime(weekEndDate);
		Integer activeDevice      = analysisStatisticalService.summaryActiveDevice(weekBeginDateTime, weekEndDateTime);
		DeviceWeekActiveStatistical weekActiveStatistical = analysisStatisticalService.getWauStatistical(weekCount, DateUtil.beginOfMonth(current));
		if (Objects.isNull(weekActiveStatistical)) {
			weekActiveStatistical = new DeviceWeekActiveStatistical();
		}else {
			weekActiveStatistical.setUpdateTime(new Date());
		}
		weekActiveStatistical.setWeekActiveCount(activeDevice).setWeekCount(weekCount);
		weekActiveStatistical.setStatisticalDate(DateUtil.beginOfMonth(current));
		analysisStatisticalService.saveWeekActiveStatistical(weekActiveStatistical);
	}


	/**
	 * 判断定时任务是否需要触发执行
	 * 判断条件：当前日期是当月自然周的最后一天，即周日
	 *
	 * @return 是否触发执行
	 */
	private static boolean isTrigger (Date date) {
		//当前日期是星期几
		int dayOfWeek = DateUtil.dayOfWeek(date);
		//当前日期是否是这个月最后一天
		boolean lastDayOfMonth = DateUtil.isLastDayOfMonth(date);

		//等于1时表示周日,或者当前日期是当月最后一天，直接触发
		return dayOfWeek == 1 || lastDayOfMonth;
	}

	/**
	 * 判断当前周是否是当月的最后一周
	 */
	private static boolean isLastWeekOfMonth (DateTime date) {
		// 获取当月最后一天（默认时间为 23:59:59.999）
		DateTime lastDayOfMonth = DateUtil.endOfMonth(date);

		// 获取最后一天所在自然周的开始日期（周一）
		// 明确指定周起始日为周一
		DateTime lastWeekStart = DateUtil.beginOfWeek(lastDayOfMonth, true);

		// 当前日期 >= 最后一周开始日期，则属于最后一周
		return !date.isBefore(lastWeekStart);
	}

	@Override
	public void manuallyTrigger (String date) {
		log.info("手动执行设备Wau统计  设备统计数据归档定时任务开始!");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();

		DateTime dateTime = DateUtil.parseDate(date);
		wauAnalysisStatistical(dateTime);

		stopWatch.stop();
		double durationInSeconds = stopWatch.getTotalTimeSeconds();
		log.info("手动执行设备Wau统计  设备统计数据归档定时任务结束! 耗时：{} 秒", durationInSeconds);
	}

	@Override
	public void afterPropertiesSet () {
		ManuallyJobFactory.registerManuallyJob(ManuallyJobType.WAU.getJobType(), this);
	}
}
