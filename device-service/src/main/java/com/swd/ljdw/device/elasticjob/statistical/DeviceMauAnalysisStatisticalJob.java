package com.swd.ljdw.device.elasticjob.statistical;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasFunctionService;
import com.swd.ljdw.api.pojo.function.pack.RemoteSummaryOrderDeviceReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSummaryOrderDeviceVo;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.ManuallyJobType;
import com.swd.ljdw.device.entity.po.statistical.DeviceMonthAnalysisStatistical;
import com.swd.ljdw.device.entity.po.statistical.DeviceRecallStatistical;
import com.swd.ljdw.device.entity.po.statistical.DeviceRetentionRateStatistical;
import com.swd.ljdw.device.handler.ManuallyJobFactory;
import com.swd.ljdw.device.handler.ManuallyJobHandler;
import com.swd.ljdw.device.service.statistical.DeviceAnalysisStatisticalService;
import com.swd.ljdw.device.service.statistical.RemoteService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * @description: 设备月活跃数据分析统计、周活跃数据分析统计、日活跃设备数分析统计
 * @author: yanliang
 * @create: 2025-05-21 11:11
 *
 * 国内生产环境 每月最后一天23:00:00时开始执行
 * 海外生产环境 每月最后一天16：00分执行
 **/

@Slf4j
@Component
@CustomJob (cron ="${elasticJob.job.mau.month}", jobStrategy = JobStrategy.SIMPLE)
public class DeviceMauAnalysisStatisticalJob extends BaseSimpleJob implements ManuallyJobHandler {

	@Resource
	private DeviceAnalysisStatisticalService analysisStatisticalService;

	@Resource
	private RemoteService remoteService;

	@Resource
	private RemoteSaasFunctionService remoteSaasFunctionService;

	//设备激活carIds归档类型
	public static final Integer ACTIVE_CAR_IDS_ARCHIVE_TYPE = 0;

	//设备流失carIds归档类型
	public static final Integer LOSS_CAR_IDS_ARCHIVE_TYPE = 1;

	public static final String ENV = "prod";

	@Override
	protected void doExecute (ShardingContext shardingContext) {

		log.info("设备Mau统计  设备统计数据归档定时任务开始!");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		String jobParameter = shardingContext.getJobParameter();
		if (StringUtils.isNotBlank(jobParameter)) {
			log.info("设备Mau统计 同步设备流失量开始 job参数{}", jobParameter);
//			syncLossCount(jobParameter);
			mauAnalysisStatistical(jobParameter);
			stopWatch.stop();
			double durationInSeconds = stopWatch.getTotalTimeSeconds();
			log.info("设备Mau统计 同步设备流失量结束 耗时：{} 秒", durationInSeconds);
			return;
		}

		mauAnalysisStatistical(jobParameter);
		stopWatch.stop();
		double durationInSeconds = stopWatch.getTotalTimeSeconds();
		log.info("设备Mau统计  设备统计数据归档定时任务结束! 耗时：{} 秒", durationInSeconds);
	}

	/**
	 * 同步设备流失量数据
	 * @param jobParameter 任务参数，格式为日期字符串(yyyy-MM-dd)
	 */
	public void syncLossCount (String jobParameter) {
	    if (StringUtils.isBlank(jobParameter)) {
	        return;
	    }
	    // 获取当前时间
	    DateTime current = DateUtil.parseDate(jobParameter);
	    // 统计设备流失量
	    Integer lossCount = summaryLossCountDevice(current);
	    // 获取当月统计指标数据
	    DeviceMonthAnalysisStatistical monthAnalysisStatistical = getMonthAnalysisStatistical(current);
	    if (Objects.isNull(monthAnalysisStatistical)) {
	        return;
	    }
	    // 更新统计时间和流失量数据
	    monthAnalysisStatistical.setUpdateTime(new Date());
	    monthAnalysisStatistical.setLossCount(lossCount);
	    // 保存统计数据
	    saveMauAnalysisStatisticalData(monthAnalysisStatistical);
	}

	public void mauAnalysisStatistical (String currentTime) {

		//当月开始时间与结束时间
		DateTime current = DateUtil.date();
		if (StringUtils.isNotBlank(currentTime)) {
			current = DateUtil.parseDate(currentTime);
		}
		String currentMonthBeginTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(current));
		String currentMonthEndTime   = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));

		//新导入设备总量
		List<Long> carIds = summaryNewImportCarIds(currentMonthBeginTime, currentMonthEndTime);
		//激活设备carIds写入归档表
		saveActiveCarIds(carIds, DateUtil.beginOfMonth(current));

		//Mau月活跃设备设备总量
		Integer monthActiveCount = summaryMonthActiveDevice(currentMonthBeginTime, currentMonthEndTime);

		//设备流失量
		Integer lossCount = summaryLossCountDevice(current);
		DeviceMonthAnalysisStatistical monthAnalysisStatistical = getMonthAnalysisStatistical(current);

		//待续费设备总量
		Integer waitRenewalCount = Optional.ofNullable(monthAnalysisStatistical).map(DeviceMonthAnalysisStatistical::getWaitRenewalCount).orElse(0);

		//已续费设备总量，查询一个月内的平台订单imei号的设备数量
		//查询本月待续费设备详情
		List<String> waitRenewalDeviceCarIds = analysisStatisticalService.listWaitRenewalDeviceDetail(DateUtil.beginOfMonth(current));
		//已续费设备总量=查询月初待续费详表设备中在本月已续费的设备数量
		Integer renewedCount = summaryRenewedCountDevice(currentMonthBeginTime, currentMonthEndTime, waitRenewalDeviceCarIds);

		//未续费设备总量=待续费-已续费
		Integer notRenewedCount = summaryNotRenewedCountDevice(waitRenewalCount, renewedCount);

		//设备续费率=已续费/待续费设备总量
		BigDecimal renewalRate = calculateRenewalRate(renewedCount, waitRenewalCount);

		//统计使用硬件设备、并使用IOT平台的卡 ，并且本月使用练练大于0的设备总量
		Integer notUsedIot = summaryNotUsedIot(current);

		if (Objects.isNull(monthAnalysisStatistical)) {
			monthAnalysisStatistical = new DeviceMonthAnalysisStatistical();
		}else {
			monthAnalysisStatistical.setUpdateTime(new Date());
		}
		monthAnalysisStatistical
				.setNewImportCount(carIds.size())
				.setMonthActiveCount(monthActiveCount)
				.setLossCount(lossCount)
				.setWaitRenewalCount(waitRenewalCount)
				.setUnrenewedCount(notRenewedCount)
				.setRenewalRate(renewalRate)
				.setRenewedCount(renewedCount)
				.setNotUsedIot(notUsedIot)
				.setStatisticalDate(DateUtil.beginOfMonth(current));

		saveMauAnalysisStatisticalData(monthAnalysisStatistical);

		//统计设备留存率
		retentionRateStatistical(current);

		//统计设备召回量
		recallStatistical(current);

	}

	private void recallStatistical (DateTime current) {
		// 留存率统计周期：2025年6月至2025年11月（包含起止月份）
		DateTime cycleStart = DateUtil.parseDate("2025-06-01 00:00:00");
		DateTime cycleEnd = DateUtil.parseDate("2026-12-01 00:00:00");
		// 确保当前日期不超过统计周期
		if (current.after(cycleEnd)) {
			log.warn("当前日期超过统计周期结束时间，不执行统计");
			return;
		}
		// 获取当前月份的最后一天
		DateTime currentMonthEnd = DateUtil.endOfMonth(new DateTime(current));

		// 计算需要统计的月份范围（从起始月到当前月的前一个月）
		int maxImportMonthOffset = (int) (DateUtil.betweenMonth(cycleStart, currentMonthEnd, true) - 1);
		if (maxImportMonthOffset < 0) {
			log.info("尚未到第一个统计周期，不执行统计");
			return;
		}
		List<DeviceRecallStatistical> recallStatisticalList = new ArrayList<>();

		// 遍历所有需要统计的导入月份（从cycleStart到当前月的前一个月）
		for (int importMonthOffset = 0; importMonthOffset <= maxImportMonthOffset; importMonthOffset++) {
			DateTime lossMonth = DateUtil.offsetMonth(cycleStart, importMonthOffset);

			// 获取该月份新导入的设备ID列表
			List<Long> lossDeviceIds = analysisStatisticalService.getDeviceMonthlyStatisticalArchiveByType(lossMonth, LOSS_CAR_IDS_ARCHIVE_TYPE);
			if (CollectionUtils.isEmpty(lossDeviceIds)) {
				log.debug("{}没有新导入的设备，跳过统计", lossMonth.toString("yyyy-MM"));
				continue;
			}

			// 统计这些设备在当前月份的上线情况
			int totalLoss = lossDeviceIds.size();
			String   currentMonthBeginUtc = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(currentMonthEnd));
			String   currentMonthEndUtc   = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(currentMonthEnd));

			int onlineCount = analysisStatisticalService.countDeviceOnlineByTimeRange(lossDeviceIds, currentMonthBeginUtc, currentMonthEndUtc);

			DeviceRecallStatistical recallStatistical=new DeviceRecallStatistical()
					.setLoseCount(totalLoss)
					.setNextOnlineCount(onlineCount)
					.setPeriod((int) DateUtil.betweenMonth(lossMonth, currentMonthEnd, true));

			recallStatistical.setStatisticalDate(DateUtil.beginOfMonth(lossMonth));
			recallStatistical.setCreateTime(DateTimeUtil.getUTCNowTimeDate());
			recallStatistical.setUpdateTime(DateTimeUtil.getUTCNowTimeDate());
			recallStatisticalList.add(recallStatistical);
		}
		saveOrUpdateRecallStatistical(recallStatisticalList);
	}

	private void saveOrUpdateRecallStatistical (List<DeviceRecallStatistical> recallStatisticalList) {

		if (CollectionUtils.isEmpty(recallStatisticalList)) {
			return;
		}
		analysisStatisticalService.saveOrUpdateRecallStatistical(recallStatisticalList);
	}

	/**
	 * 统计设备留存率（按月份周期统计）
	 * 规则：在每月最后一天，统计所有之前月份导入的设备在当前月份的上线情况
	 * @param current 当前日期，用于确定统计范围
	 *
	 * example:
	 * 6月统计：
	 * 6月第1月设备留存率：6月留存设备中 7月上线过一次
	 *
	 * 7月统计：
	 * 6月第2月设备留存率：6月留存设备中 8月上线过一次
	 * 7月第1月设备留存率：7月留存设备中 8月上线过一次
	 *
	 * 8月统计：
	 * 6月第3月设备留存率：6月留存设备中 9月上线过一次
	 * 7月第2月设备留存率：7月留存设备中 9月上线过一次
	 * 8月第1月设备留存率：8月留存设备中 9月上线过一次
	 *
	 * 9月统计：
	 * 6月第4月设备留存率：6月留存设备中 10月上线过一次
	 * 7月第3月设备留存率：7月留存设备中 10月上线过一次
	 * 8月第2月设备留存率：8月留存设备中 10月上线过一次
	 * 9月第1月设备留存率：9月留存设备中 10月上线过一次
	 */
	public void retentionRateStatistical(Date current) {
		// 留存率统计周期：2025年6月至2025年11月（包含起止月份）
		DateTime cycleStart = DateUtil.parseDate("2025-06-01 00:00:00");
		DateTime cycleEnd = DateUtil.parseDate("2026-12-01 00:00:00");

		// 确保当前日期不超过统计周期
		if (current.after(cycleEnd)) {
			log.warn("当前日期超过统计周期结束时间，不执行统计");
			return;
		}

		// 获取当前月份的最后一天
		DateTime currentMonthEnd = DateUtil.endOfMonth(new DateTime(current));

		// 计算需要统计的月份范围（从起始月到当前月的前一个月）
		int maxImportMonthOffset = (int) (DateUtil.betweenMonth(cycleStart, currentMonthEnd, true) - 1);
		if (maxImportMonthOffset < 0) {
			log.info("尚未到第一个统计周期，不执行统计");
			return;
		}

		List<DeviceRetentionRateStatistical> rateStatisticalList = new ArrayList<>();

		// 遍历所有需要统计的导入月份（从cycleStart到当前月的前一个月）
		for (int importMonthOffset = 0; importMonthOffset <= maxImportMonthOffset; importMonthOffset++) {
			DateTime importMonth = DateUtil.offsetMonth(cycleStart, importMonthOffset);

			// 获取该月份新导入的设备ID列表
			List<Long> importedDeviceIds = analysisStatisticalService.getDeviceMonthlyStatisticalArchiveByType(importMonth, ACTIVE_CAR_IDS_ARCHIVE_TYPE);
			if (CollectionUtils.isEmpty(importedDeviceIds)) {
				log.debug("{}没有新导入的设备，跳过统计", importMonth.toString("yyyy-MM"));
				continue;
			}

			// 统计这些设备在当前月份的上线情况
			int totalImported = importedDeviceIds.size();
			String   currentMonthBeginUtc = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(currentMonthEnd));
			String   currentMonthEndUtc   = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(currentMonthEnd));

			int onlineCount = analysisStatisticalService.countDeviceOnlineByTimeRange(importedDeviceIds, currentMonthBeginUtc, currentMonthEndUtc);
			// 创建并设置留存率统计对象
			DeviceRetentionRateStatistical rateStatistical = new DeviceRetentionRateStatistical()
					.setImportCount(totalImported)
					.setNextOnlineCount(onlineCount)
					.setStatisticalRate(calculateRetentionRate(totalImported, onlineCount))
					// 计算周期：当前月与导入月的差值
					.setPeriod((int) DateUtil.betweenMonth(importMonth, currentMonthEnd, true));

			rateStatistical.setStatisticalDate(DateUtil.beginOfMonth(importMonth));
			rateStatistical.setCreateTime(DateTimeUtil.getUTCNowTimeDate());
			rateStatistical.setUpdateTime(DateTimeUtil.getUTCNowTimeDate());

			rateStatisticalList.add(rateStatistical);
		}

		saveOrUpdateRetentionRates(rateStatisticalList);
	}


	private void saveOrUpdateRetentionRates (List<DeviceRetentionRateStatistical> rateStatisticalList) {
		if(CollectionUtils.isEmpty(rateStatisticalList)){
			return;
		}
		analysisStatisticalService.saveOrUpdateRetentionRates(rateStatisticalList);
	}



	private BigDecimal calculateRetentionRate (int importCount, int onlineCount) {

		if (importCount == 0 || onlineCount == 0) {
			return new BigDecimal(0);
		}
		BigDecimal importDecimal = new BigDecimal(importCount);
		return new BigDecimal(onlineCount).divide(importDecimal, 2, RoundingMode.HALF_UP);
	}



	/**
	 * 统计使用硬件设备、并使用IOT平台的卡 ，并且本月使用练练大于0的设备总量
	 * 1、设备最后上线时间为上上个月月底（例如当前是7月，则筛选最后上线时间为5月31日之前的设备）
	 * 2、过滤掉没有 “ICCID”信息的设备
	 * 3、拿到这些设备，去CMP生产环境对比卡池，筛选出 “本月流量 ＞ 0”的设备
	 * @param current
	 * @return
	 */
	private Integer summaryNotUsedIot (DateTime current) {
		// 获取上个月的时间
		DateTime lastMonth = DateUtil.offsetMonth(current, -1);

		// 获取上个月开始时间的UTC格式
		String currentMonthBeginTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(lastMonth));
		// 获取当前月结束时间的UTC格式
		String currentMonthEndTime = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));

		// 获取上上个月的时间
		DateTime twoMonthsAgo = DateUtil.offsetMonth(current, -2);
		// 获取上上个月结束时间的UTC格式
		String twoMonthsAgoEndTime = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(twoMonthsAgo));


		//获取最后上线时间为上上个月月底（例如当前是7月，则筛选最后上线时间为5月31日之前的设备）
		List<String> iccIds = analysisStatisticalService.getCarIccIdsByLastOnlineTime(currentMonthBeginTime, currentMonthEndTime, twoMonthsAgoEndTime,null);
		if (CollectionUtils.isEmpty(iccIds)) {
			return 0;
		}
		//远程调用cmp平台查询哪些iccid本月有流量使用
		List<String> remoteIccIds = remoteService.getDataUsageIccIds(iccIds, DateUtil.beginOfMonth(current));
		return remoteIccIds.size();
	}

	private void saveActiveCarIds (List<Long> carIds, Date statisticalDate) {
		if(CollectionUtils.isEmpty(carIds)){
			return;
		}
		analysisStatisticalService.saveCarIdsArchive(carIds, statisticalDate, ACTIVE_CAR_IDS_ARCHIVE_TYPE);

	}

	/**
	 * 保存统计数据
	 */
	private void saveMauAnalysisStatisticalData (DeviceMonthAnalysisStatistical monthAnalysisStatistical) {

		analysisStatisticalService.saveMauAnalysisStatisticalData(monthAnalysisStatistical);
	}

	/**
	 * 已续费设备总量 查询一个月内的平台订单支付记录
	 * @param currentMonthBeginTime 当月开始时间
	 * @param currentMonthEndTime 当月结束时间
	 * @return 已续费设备总量
	 */
	private Integer summaryRenewedCountDevice (String currentMonthBeginTime, String currentMonthEndTime, List<String> waitRenewalDeviceCarIds) {

		RemoteSummaryOrderDeviceReqDto reqDto = new RemoteSummaryOrderDeviceReqDto().setCurrentMonthBeginTime(currentMonthBeginTime)
				.setCurrentMonthEndTime(currentMonthEndTime)
				.setWaitRenewalDeviceImeiList(waitRenewalDeviceCarIds);
		JsonResult<RemoteSummaryOrderDeviceVo> summaryOrderRenewedDeviceCount = remoteSaasFunctionService.summaryOrderRenewedDeviceCount(reqDto);

		return Optional.ofNullable(summaryOrderRenewedDeviceCount)
				.map(JsonResult::getData)
				.map(RemoteSummaryOrderDeviceVo::getTotalDevice)
				.orElse(0);
	}

	/**
	 * 计算设备续费率=已续费/待续费设备总量
	 * @param renewedCount 已续费设备
	 * @param waitRenewalCount 待续费设备
	 * @return 设备续费率
	 */
	private BigDecimal calculateRenewalRate (Integer renewedCount, Integer waitRenewalCount) {
		if (renewedCount == null || waitRenewalCount == null || waitRenewalCount == 0) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}

		BigDecimal renewed = new BigDecimal(renewedCount);
		BigDecimal waitRenewal = new BigDecimal(waitRenewalCount);
		BigDecimal renewalRate = renewed.divide(waitRenewal, 4, RoundingMode.HALF_UP);

		return renewalRate.setScale(2, RoundingMode.HALF_UP);
	}

	/**
	 * 统计未续费设备总量=待续费-已续费
	 * @param waitRenewalCount 待续费设备
	 * @param renewedCount 已续费设备
	 * @return 未续费设备总量
	 */
	private Integer summaryNotRenewedCountDevice (Integer waitRenewalCount, Integer renewedCount) {

		if (waitRenewalCount == 0) {
			return waitRenewalCount;
		}
		int notRenewedCount = Math.subtractExact(waitRenewalCount, renewedCount);
		return Math.max(notRenewedCount, 0);
	}

	/**
	 * 获取当月统计指标数据
	 * @param currentDate 当月日期
	 * @return 当月统计指标数据
	 */
	private DeviceMonthAnalysisStatistical getMonthAnalysisStatistical (DateTime currentDate) {

		DateTime currentMonthBeginDate = DateUtil.beginOfMonth(currentDate);
		return analysisStatisticalService.getMonthAnalysisStatistical(currentMonthBeginDate);
	}

	/**
	 * 上上个月（例如今日9月，上上个月就是7月）有上线，但8月和9月没有上线的设备总量
	 * @return 设备流失量
	 */
	public Integer summaryLossCountDevice (Date current) {

		// 获取上个月的时间
		DateTime lastMonth = DateUtil.offsetMonth(current, -1);

		// 获取上个月开始时间的UTC格式
		String currentMonthBeginTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(lastMonth));
		// 获取当前月结束时间的UTC格式
		String currentMonthEndTime = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));

		// 获取上上个月的时间
		DateTime twoMonthsAgo = DateUtil.offsetMonth(current, -2);
		// 获取上上个月开始时间的UTC格式
		String twoMonthsAgoStartTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(twoMonthsAgo));
		// 获取上上个月结束时间的UTC格式
		String twoMonthsAgoEndTime = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(twoMonthsAgo));

		List<Long> carIds = analysisStatisticalService.summaryLossCarIds(currentMonthBeginTime, currentMonthEndTime, twoMonthsAgoStartTime, twoMonthsAgoEndTime);
		if(CollectionUtil.isNotEmpty(carIds)) {
			//归档设备流失量具体有哪些设备
			analysisStatisticalService.saveCarIdsArchive(carIds, DateUtil.beginOfMonth(current), LOSS_CAR_IDS_ARCHIVE_TYPE);
		}
		return carIds.size();
	}

	public static void main (String[] args) {

		DateTime current = DateUtil.parseDateTime("2025-06-01 00:00:00");
		// 获取上个月的时间
		DateTime lastMonth = DateUtil.offsetMonth(current, -1);

		// 获取上个月开始时间的UTC格式
		String currentMonthBeginTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(lastMonth));
		// 获取当前月结束时间的UTC格式
		String currentMonthEndTime = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));

		System.out.println(currentMonthBeginTime+" "+currentMonthEndTime);

		// 获取上上个月的时间
		DateTime twoMonthsAgo = DateUtil.offsetMonth(current, -2);
		// 获取上上个月开始时间的UTC格式
		String twoMonthsAgoStartTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(twoMonthsAgo));
		// 获取上上个月结束时间的UTC格式
		String twoMonthsAgoEndTime = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(twoMonthsAgo));

		System.out.println(twoMonthsAgoStartTime+" "+twoMonthsAgoEndTime);


		String   importStart = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(current));
		String   importEnd   = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));

		System.out.println(importStart+" "+importEnd);


	}



	private List<Long> summaryNewImportCarIds (String currentMonthBeginTime, String currentMonthEndTime) {


		return analysisStatisticalService.summaryNewImportCarIds(currentMonthBeginTime,currentMonthEndTime);
	}

	/**
	 * 统计自然月内新导入的设备
	 * @param monthStartTime 自然月开始时间 yyyy-MM-dd HH:mm:ss
	 * @param monthEndTime 自然月结束时间 yyyy-MM-dd HH:mm:ss
	 * @return 新导入的设备数
	 */
	private Integer summaryNewImportDevice (String monthStartTime, String monthEndTime) {

		return analysisStatisticalService.summaryNewImportDevice(monthStartTime, monthEndTime);
	}

	/**
	 * 统计自然月活跃的设备
	 * @param monthStartTime 自然月开始时间 yyyy-MM-dd HH:mm:ss
	 * @param monthEndTime 自然月结束时间 yyyy-MM-dd HH:mm:ss
	 * @return 自然月活跃的设备数
	 */
	private Integer summaryMonthActiveDevice (String monthStartTime, String monthEndTime) {

		return analysisStatisticalService.summaryActiveDevice(monthStartTime, monthEndTime);
	}

	@Override
	public void manuallyTrigger (String extendField) {
		log.info("手动执行设备Mau统计  设备统计数据归档定时任务开始!");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		mauAnalysisStatistical(extendField);
		stopWatch.stop();
		double durationInSeconds = stopWatch.getTotalTimeSeconds();
		log.info("手动执行设备Mau统计  设备统计数据归档定时任务结束! 耗时：{} 秒", durationInSeconds);
	}

	@Override
	public void afterPropertiesSet () {

		ManuallyJobFactory.registerManuallyJob(ManuallyJobType.MAU.getJobType(), this);
	}
}
