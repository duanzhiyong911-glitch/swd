package com.swd.ljdw.device.elasticjob.statistical;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasFunctionService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.function.pack.RemoteSummaryOrderDeviceReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSummaryOrderDeviceVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteWaitRenewalDeviceReqDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteChildIdResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserEnterpriseSimpleDto;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.SaveSalesStatisticalDto;
import com.swd.ljdw.device.entity.dto.SummaryDeviceCountDto;
import com.swd.ljdw.device.entity.dto.SummaryUserLossCountDto;
import com.swd.ljdw.device.entity.dto.SummaryUserWaitRenewalDto;
import com.swd.ljdw.device.entity.po.statistical.DeviceSalesStatistical;
import com.swd.ljdw.device.entity.po.statistical.DeviceWaitRenewalDetail;
import com.swd.ljdw.device.entity.po.statistical.DeviceWaitRenewalStatistical;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.statistical.DeviceAnalysisStatisticalService;
import com.swd.ljdw.device.service.statistical.RemoteService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @description: 经销商销售设备统计定时任务
 * @author: yanliang
 * @create: 2025-05-22 17:30
 * <p>
 * 国内 每月最后一天的23点30分执行
 * 国外 每月最后一天 17：00触发执行
 * 具体以nacos配置为准
 **/

@Slf4j
@Component
@CustomJob (cron = "${elasticJob.job.mau.sales}", jobStrategy = JobStrategy.SIMPLE)
public class DeviceSalesStatisticalJob extends BaseSimpleJob {

	/**
	 * redis 客户账号配置key
	 */
	@Value ("${mau.redis.userKey}")
	public String mauRedisUserKey;

	@Resource
	private RedisService redisService;
	@Resource
	private RemoteUserService remoteUserService;
	@Resource
	private RemoteService remoteService;
	@Resource
	private DeviceAnalysisStatisticalService analysisStatisticalService;
	@Resource
	private ThreadPoolTaskExecutor    salesStatisticalThreadPool;
	@Resource
	private RemoteSaasFunctionService remoteSaasFunctionService;

	/**
	 * 经销商用户
	 */
	public static final Integer DEALER_STATISTICAL_TYPE = 0;

	/**
	 * 普通用户
	 */
	public static final Integer ORDINARY_STATISTICAL_TYPE = 1;

	/**
	 * 默认值
	 */
	public static final Integer INTEGER_ZERO = 0;
	public static final Double  DOUBLE_ZERO  = 0.0;

	public static final Integer SPLIT_SIZE = 1000;

	@Override
	protected void doExecute (ShardingContext shardingContext) {
		log.info("客户销售设备情况统计数据归档定时任务开始!");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		String jobParameter = shardingContext.getJobParameter();
		if (StringUtils.isNotBlank(jobParameter)) {
			log.info("客户销售设备情况统计数据 同步设备流失量开始 job参数{}", jobParameter);
//			syncLossCount(jobParameter);

			salesDeviceStatistical(jobParameter);
			ordinaryUserStatistical(jobParameter);
			stopWatch.stop();
			double durationInSeconds = stopWatch.getTotalTimeSeconds();
			log.info("客户销售设备情况统计数据 同步设备流失量结束 耗时：{} 秒", durationInSeconds);
			return;
		}

		salesDeviceStatistical(null);

		stopWatch.stop();
		double durationInSeconds = stopWatch.getTotalTimeSeconds();
		log.info("客户销售设备情况统计数据归档定时任务结束! 耗时：{} 秒", durationInSeconds);


		log.info("普通客户设备汇总情况数据归档定时任务开始!");
		StopWatch stopWatch2 = new StopWatch();
		stopWatch2.start();
		ordinaryUserStatistical(null);
		stopWatch2.stop();
		double durationInSeconds2 = stopWatch2.getTotalTimeSeconds();
		log.info("普通客户设备汇总情况数据归档定时任务结束! 耗时：{} 秒", durationInSeconds2);

	}

	/**
	 * 同步客户设备流失量数据
	 * 1. 从Redis获取配置的客户账号列表
	 * 2. 通过远程服务获取客户企业信息
	 * 3. 计算指定时间点的设备流失量
	 * 4. 更新客户销售统计数据中的流失量字段
	 *
	 * @param currentTime 指定的当前时间字符串(格式: yyyy-MM-dd)，为空则使用系统当前时间
	 */
	private void syncLossCount (String currentTime) {
		// 1. 从Redis获取配置的客户账号列表
		Set<String> accounts = redisService.members(mauRedisUserKey);
		if (accounts.isEmpty()) {
			return;
		}

		// 2. 通过远程服务获取客户企业信息
		JsonResult<List<RemoteUserEnterpriseSimpleDto>> userByAccounts = remoteUserService.getUserByAccounts(new ArrayList<>(accounts),2);
		if (Objects.isNull(userByAccounts) || CollectionUtils.isEmpty(userByAccounts.getData())) {
			return;
		}
		List<RemoteUserEnterpriseSimpleDto> userEnterpriseSimpleList = userByAccounts.getData();
		// 提取去重后的企业ID列表
		List<Long> entIds = userEnterpriseSimpleList.stream().map(RemoteUserEnterpriseSimpleDto::getEntId).distinct().collect(Collectors.toList());

		// 3. 计算指定时间点的设备流失量
		Map<Long, Integer> lossCountMap = syncLatestLossCountByCurrentTime(entIds, currentTime);
		// 获取当月开始时间
		DateTime beginOfMonth = DateUtil.beginOfMonth(DateUtil.parseDate(currentTime));

		// 查询当月是否已存在客户销售统计数据
		Map<Long, DeviceSalesStatistical> salesStatisticalMap = getExistStatisticalMap(entIds, beginOfMonth, DEALER_STATISTICAL_TYPE);

		// 4. 更新客户销售统计数据中的流失量字段
		syncLatestLossCount(userEnterpriseSimpleList, lossCountMap, salesStatisticalMap);
	}

	/**
	 * 同步最新的设备流失量数据到统计记录中
	 *
	 * @param userEnterpriseSimpleList 客户企业信息列表
	 * @param lossCountMap 企业ID与设备流失量的映射关系
	 * @param salesStatisticalMap 企业ID与已有销售统计数据的映射关系
	 */
	private void syncLatestLossCount(List<RemoteUserEnterpriseSimpleDto> userEnterpriseSimpleList, Map<Long, Integer> lossCountMap,
			Map<Long, DeviceSalesStatistical> salesStatisticalMap) {
		// 待更新的统计记录列表
		List<DeviceSalesStatistical> salesStatisticalList = new ArrayList<>();
		// 遍历所有客户企业信息
		for (RemoteUserEnterpriseSimpleDto userEnterpriseSimpleDto : userEnterpriseSimpleList) {
			Long    entId     = userEnterpriseSimpleDto.getEntId();
			Integer lossCount = lossCountMap.getOrDefault(entId, INTEGER_ZERO);
			DeviceSalesStatistical statistical = salesStatisticalMap.getOrDefault(entId, null);
			if (Objects.isNull(statistical)) {
				continue;
			}
			statistical.setLossCount(lossCount);
			statistical.setUpdateTime(DateUtil.date());
			statistical.setUserAccount(userEnterpriseSimpleDto.getUserAccount());
			statistical.setSalesPerson(userEnterpriseSimpleDto.getSalesPerson());
			salesStatisticalList.add(statistical);
		}
		analysisStatisticalService.batchSaveSalesDeviceStatistical(salesStatisticalList);
	}

	/**
	 * 根据指定时间同步最新的设备流失量数据
	 *
	 * @param entIds 企业ID列表，需要统计的企业集合
	 * @param currentTime 指定的当前时间字符串，可为空(使用系统当前时间)
	 * @return Map<Long, Integer> 返回企业ID与对应设备流失量的映射关系
	 */
	public Map<Long, Integer> syncLatestLossCountByCurrentTime (List<Long> entIds, String currentTime) {
	    // 获取当前时间，如果参数currentTime不为空则使用指定时间
	    DateTime current = DateUtil.date();
	    if (Objects.nonNull(currentTime)) {
	        current = DateUtil.parseDate(currentTime);
	    }

	    // 计算上个月的时间范围
	    DateTime lastMonth = DateUtil.offsetMonth(current, -1);
	    // 获取上个月开始时间的UTC格式字符串
	    String currentMonthBeginTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(lastMonth));
	    // 获取当前月结束时间的UTC格式字符串
	    String currentMonthEndTime = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));

	    // 计算上上个月的时间范围
	    DateTime twoMonthsAgo = DateUtil.offsetMonth(current, -2);
	    // 获取上上个月开始时间的UTC格式字符串
	    String twoMonthsAgoStartTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(twoMonthsAgo));
	    // 获取上上个月结束时间的UTC格式字符串
	    String twoMonthsAgoEndTime = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(twoMonthsAgo));

	    // 调用统计服务获取流失量数据，并转换为企业ID与流失量的映射关系
	    return analysisStatisticalService
	            .summaryLossCountDeviceByEntIds(entIds, currentMonthBeginTime, currentMonthEndTime, twoMonthsAgoStartTime, twoMonthsAgoEndTime)
	            .stream()
	            .collect(Collectors.toMap(SummaryUserLossCountDto::getEntId, SummaryUserLossCountDto::getLossDeviceCount, (p, c) -> c));
	}

	public void ordinaryUserStatistical (String currentTime) {
		//1. 从Redis获取配置的客户账号列表
		Set<String> accounts = redisService.members(mauRedisUserKey);
		if (accounts.isEmpty()) {
			return;
		}

		//2. 通过远程服务获取客户企业信息
		JsonResult<List<RemoteUserEnterpriseSimpleDto>> userByAccounts = remoteUserService.getOrdinaryUserByAccounts(new ArrayList<>(accounts),3);
		if (Objects.isNull(userByAccounts) || CollectionUtils.isEmpty(userByAccounts.getData())) {
			return;
		}

		//当月开始时间与结束时间（用于后续统计）
		DateTime current = DateUtil.date();
		if (Objects.nonNull(currentTime)) {
			current = DateUtil.parseDate(currentTime);
		}
		DateTime beginOfMonth          = DateUtil.beginOfMonth(current);
		String   currentMonthBeginTime = DateTimeUtil.getUTCTime(beginOfMonth);
		String   currentMonthEndTime   = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));
		//获取客户企业ID列表（去重）
		List<RemoteUserEnterpriseSimpleDto> userEnterpriseSimpleList = userByAccounts.getData();
		List<Long> totalEntIds = userEnterpriseSimpleList.stream().map(RemoteUserEnterpriseSimpleDto::getEntId).distinct().collect(Collectors.toList());

		for (List<Long> entIds : CollUtil.split(totalEntIds, 2000)) {

			SaveSalesStatisticalDto summaryDto = new SaveSalesStatisticalDto();
			List<CompletableFuture<Void>> allFutures = new ArrayList<>();
			//计算客户设备流失量（上个月流失设备数量）
			DateTime finalCurrent = current;
			CompletableFuture<Void> lossCountFuture = CompletableFuture.supplyAsync(() -> summaryLossCountDeviceByEntIds(entIds, finalCurrent), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setLossCountMap);
			allFutures.add(lossCountFuture);

			//统计客户当月待续费设备总量（1号时的待续费设备数量）
			CompletableFuture<Void> waitRenewalFuture = CompletableFuture.supplyAsync(() -> getUserWaitRenewal(entIds, finalCurrent), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setWaitRenewalMap);
			allFutures.add(waitRenewalFuture);

			//统计客户当月已续费设备总量=查询用户月初待续费详表设备，已这个设备基准查询本月已续费设备数量
			CompletableFuture<Void> renewalFuture = CompletableFuture.supplyAsync(() -> summaryUserRenewal(entIds, beginOfMonth, currentMonthBeginTime, currentMonthEndTime), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setRenewalMap);
			allFutures.add(renewalFuture);

			//7. 预测客户下个月到期设备总量（直属设备，去掉未激活设备）
			CompletableFuture<Void> nextMonthExpireFuture = CompletableFuture.supplyAsync(() -> summaryNextMonthExpire(entIds, finalCurrent), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setNextMonthExpireMap);
			allFutures.add(nextMonthExpireFuture);

			//7月新指标 查询客户使用了b端的设备 并且使用了cmp卡当月有流量使用情况的设备总量
			CompletableFuture<Void> notUsedIotFuture = CompletableFuture.supplyAsync(() -> summaryNotUsedIot(entIds, finalCurrent), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setNotUsedIotMap);
			allFutures.add(notUsedIotFuture);

			//8月新指标 查询客户设备总数(包含下级，设备 !=已过期、未激活)
			CompletableFuture<Void> totalDeviceFuture = CompletableFuture.supplyAsync(() -> summaryTotalDevice(entIds), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setTotalDeviceMap);
			allFutures.add(totalDeviceFuture);

			//8月新指标 查询客户直属设备数（设备状态 !=已过期、未激活）
			CompletableFuture<Void> ownedDeviceFuture = CompletableFuture.supplyAsync(() -> summaryOwnedDevice(entIds), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setOwnedDeviceMap);
			allFutures.add(ownedDeviceFuture);

			//8月新指标 查询客户设备月活跃量(直属设备)
			CompletableFuture<Void> monthActiveCountFuture = CompletableFuture.supplyAsync(() -> summaryMonthActiveCount(entIds, currentMonthBeginTime, currentMonthEndTime), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setMonthActiveCountMap);
			allFutures.add(monthActiveCountFuture);

			//8月新指标 查询客户待续费直属设备总量（当月将要停止服务的设备总量）
			CompletableFuture<Void> waitRenewalCountFuture = CompletableFuture.supplyAsync(() -> summaryWaitRenewalCount(entIds, beginOfMonth), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setWaitRenewalCountMap);
			allFutures.add(waitRenewalCountFuture);

			// 等待所有查询完成
			CompletableFuture.allOf(allFutures.toArray(new CompletableFuture[0])).join();

			//清除旧异步任务
			allFutures.clear();

			// waitRenewalMap（每月初1号）统计的待续费设备数量
			Map<Long, Integer> waitRenewalMap = summaryDto.getWaitRenewalMap();

			//当月已续费设备数量
			Map<Long, Integer> renewalMap     = summaryDto.getRenewalMap();
			//计算客户未续费设备总量（待续费-已续费）
			CompletableFuture<Void> notRenewalFuture = CompletableFuture
					.supplyAsync(() -> calculateNotRenewal(entIds, waitRenewalMap, renewalMap), salesStatisticalThreadPool)
					.thenApply(result->{
						summaryDto.setNotRenewalMap(result);
						return result;
					})
					//7月新指标 客户设备续费率=（客户待续费设备总量-未续费设备总量）/待续费设备总量
					.thenAcceptAsync(notRenewalMap->{
						Map<Long, Double> renewalRateMap = calculateRenewalRate(entIds, waitRenewalMap, notRenewalMap);
						summaryDto.setRenewalRateMap(renewalRateMap);
					});
			allFutures.add(notRenewalFuture);

			//8. 查询当月是否已存在客户销售统计数据
			CompletableFuture<Void> existSalesStatisticalFuture = CompletableFuture
					.supplyAsync(() -> getExistStatisticalMap(entIds, beginOfMonth, ORDINARY_STATISTICAL_TYPE), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setExistSalesStatisticalMap);
			allFutures.add(existSalesStatisticalFuture);
			//等待任务执行完成
			CompletableFuture.allOf(allFutures.toArray(new CompletableFuture[0])).join();

			summaryDto.setStatisticalType(ORDINARY_STATISTICAL_TYPE);

			List<RemoteUserEnterpriseSimpleDto> batchUserEnterpriseList = userEnterpriseSimpleList.stream()
					.filter(user -> entIds.contains(user.getEntId()))
					.collect(Collectors.toList());

			saveSalesDeviceStatistical(batchUserEnterpriseList, summaryDto, current);

			//10. 清空map
			summaryDto.clearMap();
		}
	}

	/**
	 * 查询客户当月月末待续费设备总量（当月最后一天的待续费设备数量）
	 * @param entIds 客户企业ID列表
	 * @param currentMonthBeginTime 当月1号时间
	 * @param currentMonthEndTime 当月最后一天时间
	 * @return 客户企业ID与当月月末待续费设备总量的映射关系
	 */
	private Map<Long, Integer> getUserEndOfMonthWaitRenewal (List<Long> entIds, String currentMonthBeginTime, String currentMonthEndTime) {
		Map<Long, Integer> endOfMonthWaitRenewalMap = new HashMap<>();
		for (List<Long> splitEntIds : CollUtil.split(entIds, SPLIT_SIZE)) {
			Map<Long, Integer> collect = analysisStatisticalService
					.getUserEndOfMonthWaitRenewal(splitEntIds, currentMonthBeginTime, currentMonthEndTime)
					.stream()
					.collect(Collectors.toMap(s -> Long.valueOf(s.getEntId()), SummaryUserWaitRenewalDto::getWaitRenewalCount, (p, c) -> c));
			endOfMonthWaitRenewalMap.putAll(collect);
		}
		return endOfMonthWaitRenewalMap;
	}

	/**
	 * 客户待续费直属设备总量（当月将要停止服务的设备总量）
	 */
	private Map<Long, Integer> summaryWaitRenewalCount (List<Long> entIds, DateTime beginOfMonth) {

		return analysisStatisticalService
				.getWaitRenewalStatisticalList(entIds, beginOfMonth)
				.stream()
				.collect(Collectors.toMap(DeviceWaitRenewalStatistical::getEntId, DeviceWaitRenewalStatistical::getWaitRenewalCount, (p, c) -> c));
	}

	/**
	 * 客户设备月活跃量(直属设备)
	 */
	private Map<Long, Integer> summaryMonthActiveCount (List<Long> entIds, String currentMonthBeginTime, String currentMonthEndTime) {

		Map<Long, Integer> monthActiveMap = new HashMap<>();
		for (List<Long> entIdList : CollUtil.split(entIds, SPLIT_SIZE)) {
			Map<Long, Integer> monthMap = analysisStatisticalService
					.summaryMonthActiveCount(entIdList, currentMonthBeginTime, currentMonthEndTime)
					.stream()
					.collect(Collectors.toMap(SummaryDeviceCountDto::getEntId, SummaryDeviceCountDto::getDeviceCount, (p, c) -> c));
			monthActiveMap.putAll(monthMap);
		}
		return monthActiveMap;
	}

	/**
	 * 客户直属设备数（设备状态 !=已过期、未激活）
	 * @param entIds 客户企业ID列表
	 * @return 客户企业ID与直属设备数的映射关系
	 */
	private Map<Long, Integer> summaryOwnedDevice (List<Long> entIds) {

		Map<Long, Integer> ownedDeviceMap = new HashMap<>();
		for (List<Long> entIdList : CollUtil.split(entIds, SPLIT_SIZE)) {
			Map<Long, Integer> ownedMap = analysisStatisticalService
					.summaryOwnedDevice(entIdList)
					.stream()
					.collect(Collectors.toMap(SummaryDeviceCountDto::getEntId, SummaryDeviceCountDto::getDeviceCount, (p, c) -> c));
			ownedDeviceMap.putAll(ownedMap);
		}
		return ownedDeviceMap;
	}
	/**
	 * 客户设备总数(包含下级，设备 !=已过期、未激活)
	 */
	private Map<Long, Integer> summaryTotalDevice (List<Long> entIds) {

		Map<Long, Integer> totalDeviceMap = new HashMap<>();
		for (Long entId : entIds) {
			List<Long> queryIds = new ArrayList<>(Collections.singletonList(entId));
			JsonResult<RemoteChildIdResDto> allChildId = remoteUserService.getAllChildId(entId);
			if (Objects.nonNull(allChildId) && Objects.nonNull(allChildId.getData())) {
				queryIds.addAll(allChildId.getData().getUserIds());
			}
			//去重
			Set<Long> queryIdSet = new HashSet<>(queryIds);
			Integer total = analysisStatisticalService.summaryTotalDevice(new ArrayList<>(queryIdSet));
			totalDeviceMap.put(entId, total);
		}
		return totalDeviceMap;
	}
	/**
	 * 客户销售设备情况统计方法
	 * 主要流程：
	 * 1. 从Redis获取配置的客户账号列表
	 * 2. 通过远程服务获取客户企业信息
	 * 3. 计算客户设备流失量（上个月流失设备数量）
	 * 4. 统计客户当月待续费设备总量
	 * 5. 统计客户当月已续费设备总量
	 * 6. 计算客户未续费设备总量（待续费-已续费）
	 * 7. 预测客户下个月待续费设备总量
	 * 8. 查询当月是否已存在客户销售统计数据
	 * 9. 保存或更新客户销售统计数据
	 */
	public void salesDeviceStatistical (String currentTime) {
		//1. 从Redis获取配置的客户账号列表
		Set<String> accounts = redisService.members(mauRedisUserKey);
		if (accounts.isEmpty()) {
			return;
		}

		//2. 通过远程服务获取客户企业信息
		JsonResult<List<RemoteUserEnterpriseSimpleDto>> userByAccounts = remoteUserService.getUserByAccounts(new ArrayList<>(accounts),2);
		if (Objects.isNull(userByAccounts) || CollectionUtils.isEmpty(userByAccounts.getData())) {
			return;
		}

		//当月开始时间与结束时间（用于后续统计）
		DateTime current = DateUtil.date();
		if (Objects.nonNull(currentTime)) {
			current = DateUtil.parseDate(currentTime);
		}
		DateTime beginOfMonth          = DateUtil.beginOfMonth(current);
		String   currentMonthBeginTime = DateTimeUtil.getUTCTime(beginOfMonth);
		String   currentMonthEndTime   = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));

		//获取客户企业ID列表（去重）
		List<RemoteUserEnterpriseSimpleDto> userEnterpriseSimpleList = userByAccounts.getData();
		List<Long> totalEntIds = userEnterpriseSimpleList.stream().map(RemoteUserEnterpriseSimpleDto::getEntId).distinct().collect(Collectors.toList());

		for (List<Long> entIds : CollUtil.split(totalEntIds, 2000)) {

			SaveSalesStatisticalDto       summaryDto = new SaveSalesStatisticalDto();
			List<CompletableFuture<Void>> allFutures = new ArrayList<>();
			//3. 计算客户设备流失量（上个月流失设备数量）
			DateTime finalCurrent = current;
			CompletableFuture<Void> lossCountFuture = CompletableFuture.supplyAsync(() -> summaryLossCountDeviceByEntIds(entIds, finalCurrent), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setLossCountMap);
			allFutures.add(lossCountFuture);

			//4. 统计客户当月待续费设备总量（1号时的待续费设备数量）
			CompletableFuture<Void> waitRenewalFuture = CompletableFuture.supplyAsync(() -> getUserWaitRenewal(entIds, finalCurrent), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setWaitRenewalMap);
			allFutures.add(waitRenewalFuture);

			//统计客户当月已续费设备总量=查询用户月初待续费详表设备，已这个设备基准查询本月已续费设备数量
			CompletableFuture<Void> renewalFuture = CompletableFuture.supplyAsync(() -> summaryUserRenewal(entIds, beginOfMonth, currentMonthBeginTime, currentMonthEndTime), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setRenewalMap);
			allFutures.add(renewalFuture);

			//7. 预测客户下个月到期设备总量（直属设备，去掉未激活设备）
			CompletableFuture<Void> nextMonthExpireFuture = CompletableFuture.supplyAsync(() -> summaryNextMonthExpire(entIds, finalCurrent), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setNextMonthExpireMap);
			allFutures.add(nextMonthExpireFuture);

			//7月新指标 查询客户使用了b端的设备 并且使用了cmp卡当月有流量使用情况的设备总量
			CompletableFuture<Void> notUsedIotFuture = CompletableFuture.supplyAsync(() -> summaryNotUsedIot(entIds, finalCurrent), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setNotUsedIotMap);
			allFutures.add(notUsedIotFuture);

			//8月新指标 查询客户设备总数(包含下级，设备 !=已过期、未激活)
			CompletableFuture<Void> totalDeviceFuture = CompletableFuture.supplyAsync(() -> summaryTotalDevice(entIds), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setTotalDeviceMap);
			allFutures.add(totalDeviceFuture);

			//8月新指标 查询客户直属设备数（设备状态 !=已过期、未激活）
			CompletableFuture<Void> ownedDeviceFuture = CompletableFuture.supplyAsync(() -> summaryOwnedDevice(entIds), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setOwnedDeviceMap);
			allFutures.add(ownedDeviceFuture);

			//8月新指标 查询客户设备月活跃量(直属设备)
			CompletableFuture<Void> monthActiveCountFuture = CompletableFuture.supplyAsync(() -> summaryMonthActiveCount(entIds, currentMonthBeginTime, currentMonthEndTime), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setMonthActiveCountMap);
			allFutures.add(monthActiveCountFuture);

			//8月新指标 查询客户待续费直属设备总量（当月将要停止服务的设备总量）
			CompletableFuture<Void> waitRenewalCountFuture = CompletableFuture.supplyAsync(() -> summaryWaitRenewalCount(entIds, beginOfMonth), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setWaitRenewalCountMap);
			allFutures.add(waitRenewalCountFuture);

			// 等待所有查询完成
			CompletableFuture.allOf(allFutures.toArray(new CompletableFuture[0])).join();

			//清除旧异步任务
			allFutures.clear();

			Map<Long, Integer> waitRenewalMap = summaryDto.getWaitRenewalMap();
			Map<Long, Integer> renewalMap     = summaryDto.getRenewalMap();
			//计算客户未续费设备总量（待续费-已续费）
			CompletableFuture<Void> notRenewalFuture = CompletableFuture
					.supplyAsync(() -> calculateNotRenewal(entIds, waitRenewalMap, renewalMap), salesStatisticalThreadPool)
					.thenApply(result->{
						summaryDto.setNotRenewalMap(result);
						return result;
					})
					//7月新指标 客户设备续费率=（客户待续费设备总量-未续费设备总量）/待续费设备总量
					.thenAcceptAsync(notRenewalMap->{
						Map<Long, Double> renewalRateMap = calculateRenewalRate(entIds, waitRenewalMap, notRenewalMap);
						summaryDto.setRenewalRateMap(renewalRateMap);
					});
			allFutures.add(notRenewalFuture);

			//8. 查询当月是否已存在客户销售统计数据
			CompletableFuture<Void> existSalesStatisticalFuture = CompletableFuture
					.supplyAsync(() -> getExistStatisticalMap(entIds, beginOfMonth, DEALER_STATISTICAL_TYPE), salesStatisticalThreadPool)
					.thenAccept(summaryDto::setExistSalesStatisticalMap);
			allFutures.add(existSalesStatisticalFuture);

			//等待任务执行完成
			CompletableFuture.allOf(allFutures.toArray(new CompletableFuture[0])).join();

			summaryDto.setStatisticalType(DEALER_STATISTICAL_TYPE);

			List<RemoteUserEnterpriseSimpleDto> batchUserEnterpriseList = userEnterpriseSimpleList.stream()
					.filter(user -> entIds.contains(user.getEntId()))
					.collect(Collectors.toList());

			//9. 保存或更新客户销售统计数据
			saveSalesDeviceStatistical(batchUserEnterpriseList, summaryDto, current);
			//10. 清空map
			summaryDto.clearMap();
		}
	}

	/**
	 * 计算客户当月已续费设备总量（当月1号到当前时间的续费数量）
	 * @param waitRenewalMap 客户当月待续费设备量
	 * @param endOfMonthWaitRenewalMap 客户当月待续费设备量（每月1号到当前时间的续费数量）
	 * @return
	 */
	private Map<Long, Integer> calculateRenewaledMap (Map<Long, Integer> waitRenewalMap, Map<Long, Integer> endOfMonthWaitRenewalMap) {

		Map<Long, Integer> renewalMap = new HashMap<>();
		for (Long endId : waitRenewalMap.keySet()) {
			Integer waitRenewalCount = waitRenewalMap.getOrDefault(endId, INTEGER_ZERO);
			Integer endOfMonthWaitRenewalCount = endOfMonthWaitRenewalMap.getOrDefault(endId, INTEGER_ZERO);
			if (waitRenewalCount.equals(INTEGER_ZERO)) {
				renewalMap.put(endId, INTEGER_ZERO);
				continue;
			}
			renewalMap.put(endId, waitRenewalCount - endOfMonthWaitRenewalCount);
		}
		return renewalMap;
	}

	/**
	 * description: 计算客户设备续费率
	 * @param userIds 用户id集合
	 * @param waitRenewalMap 客户当月待续费设备量
	 * @param notRenewalMap 客户未续费设备量
	 */
	private Map<Long, Double> calculateRenewalRate (List<Long> userIds,
			Map<Long, Integer> waitRenewalMap, Map<Long, Integer> notRenewalMap) {

		Map<Long, Double> renewalRateMap = new HashMap<>();

		for (Long userId : userIds) {
			Integer waitRenewalCount = waitRenewalMap.getOrDefault(userId, INTEGER_ZERO);
			if(waitRenewalCount.equals(INTEGER_ZERO)){
				renewalRateMap.put(userId, DOUBLE_ZERO);
				continue;
			}
			Integer notRenewalCount  = notRenewalMap.getOrDefault(userId, INTEGER_ZERO);
			if((waitRenewalCount-notRenewalCount)<=INTEGER_ZERO){
				renewalRateMap.put(userId, DOUBLE_ZERO);
				continue;
			}
			Double  renewalRate      = (double) (waitRenewalCount - notRenewalCount) / waitRenewalCount;
			renewalRateMap.put(userId, renewalRate);
		}
		return renewalRateMap;
	}

	private Map<Long, Integer> summaryNotUsedIot (List<Long> userIds,DateTime current) {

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

		return userIds.stream().collect(Collectors.toConcurrentMap(userId -> userId, userId -> {
			List<String> iccIds = analysisStatisticalService.getCarIccIdsByLastOnlineTime(currentMonthBeginTime, currentMonthEndTime, twoMonthsAgoEndTime, userId);
			if (CollectionUtils.isEmpty(iccIds)) {
				return INTEGER_ZERO;
			}
			List<String> test = remoteService.getDataUsageIccIds(iccIds, DateUtil.beginOfMonth(current));
			return test.size();
		}));
	}

	/**
	 * 获取客户当月已经存在的销售统计数据
	 * @param entIds 客户id
	 * @param statisticalDate 统计日期
	 * @return 客户销售统计数据
	 */
	private Map<Long, DeviceSalesStatistical> getExistStatisticalMap (List<Long> entIds, DateTime statisticalDate, Integer statisticalType) {

		Map<Long, DeviceSalesStatistical> deviceSalesStatisticalMap = new HashMap<>();
		for (List<Long> entIdList : CollUtil.split(entIds, 2000)) {
			Map<Long, DeviceSalesStatistical> collect = analysisStatisticalService
					.getExistStatistical(entIdList, statisticalDate, statisticalType)
					.stream()
					.collect(Collectors.toMap(DeviceSalesStatistical::getEntId, o -> o, (p, c) -> c));
			deviceSalesStatisticalMap.putAll(collect);
		}
		return deviceSalesStatisticalMap;
	}

	/**
	 * 保存销售客户 设备统计数据
	 *
	 * @param userEnterprises         客户信息
	 */
	private void saveSalesDeviceStatistical (List<RemoteUserEnterpriseSimpleDto> userEnterprises, SaveSalesStatisticalDto summaryDto, DateTime current) {

		List<DeviceSalesStatistical> salesStatisticalList = new ArrayList<>();
		DateTime beginOfMonth = DateUtil.beginOfMonth(current);
		for (RemoteUserEnterpriseSimpleDto user : userEnterprises) {
			Long entId = user.getEntId();
			Integer lossCount  = summaryDto.getLossCountMap().getOrDefault(entId, INTEGER_ZERO);
			Integer notRenewal = summaryDto.getNotRenewalMap().getOrDefault(entId, INTEGER_ZERO);
			Integer nextMonthExpire = summaryDto.getNextMonthExpireMap().getOrDefault(entId, INTEGER_ZERO);

			//7月新指标 客户设备续费率=（客户待续费设备总量-未续费设备总量）/待续费设备总量
			//7月新指标 查询客户使用了b端的设备 并且使用了cmp卡当月有流量使用情况的设备总量
			Double rate = summaryDto.getRenewalRateMap().getOrDefault(entId, DOUBLE_ZERO);
			Integer notUsedIot = summaryDto.getNotUsedIotMap().getOrDefault(entId, INTEGER_ZERO);

			//8月新指标 查询客户设备总数(包含下级，设备 !=已过期、未激活)
			Integer totalCount = summaryDto.getTotalDeviceMap().getOrDefault(entId, INTEGER_ZERO);
			//8月新指标 查询客户直属设备数（设备状态 !=已过期、未激活）
			Integer ownedDeviceCount = summaryDto.getOwnedDeviceMap().getOrDefault(entId, INTEGER_ZERO);
			//8月新指标 查询客户设备月活跃量(直属设备)
			Integer monthActiveCount = summaryDto.getMonthActiveCountMap().getOrDefault(entId, INTEGER_ZERO);
			//8月新指标 查询客户待续费设备量(直属设备)
			Integer waitRenewalCount = summaryDto.getWaitRenewalCountMap().getOrDefault(entId, INTEGER_ZERO);

			DeviceSalesStatistical statistical = summaryDto.getExistSalesStatisticalMap().getOrDefault(entId, null);
			if (Objects.isNull(statistical)) {
				statistical = new DeviceSalesStatistical();

			} else {
				statistical.setUpdateTime(new Date());
			}
			statistical.setEntId(entId)
			           .setUserAccount(user.getUserAccount())
			           .setUserName(user.getEntName())
			           .setSalesPerson(user.getSalesPerson())
			           .setSalesPersonAccount(user.getSalesPersonAccount())
			           .setLossCount(lossCount)
			           .setUnrenewedCount(notRenewal)
			           .setNextMonthExpire(nextMonthExpire)
			           .setRenewalRate(BigDecimal.valueOf(rate))
			           .setTotalDevice(totalCount)
			           .setOwnedDevice(ownedDeviceCount)
			           .setMonthActiveCount(monthActiveCount)
			           .setWaitRenewalCount(waitRenewalCount)
			           .setStatisticalType(summaryDto.getStatisticalType())
			           .setNotUsedIot(notUsedIot);
			statistical.setStatisticalDate(beginOfMonth);
			salesStatisticalList.add(statistical);
		}
		analysisStatisticalService.batchSaveSalesDeviceStatistical(salesStatisticalList);
	}

	/**
	 * 剔除掉不需要落库的数据
	 *
	 * @param statistical          已有落库数据
	 * @param lossCount            设备流失量
	 * @param notRenewal           未续费设备数量
	 * @param nextMonthWaitRenewal 下个月设备预测到期量
	 * @return 判断结果
	 */
	private boolean filterInvalidData (DeviceSalesStatistical statistical, Integer lossCount, Integer notRenewal, Integer nextMonthWaitRenewal) {

		return Objects.equals(statistical.getLossCount(), lossCount) && Objects.equals(statistical.getUnrenewedCount(), notRenewal) && Objects.equals(statistical.getNextMonthExpire(), nextMonthWaitRenewal);
	}

	/**
	 * 预测客户下个月到期设备总量（直属设备，去掉未激活设备）
	 * @param entIds 客户id
	 * @param current 当前时间
	 * @return 客户下个月到期设备总量（直属设备，去掉未激活设备）
	 */
	private Map<Long, Integer> summaryNextMonthExpire (List<Long> entIds, DateTime current) {

		DateTime dateTime           = DateUtil.offsetMonth(current, 1);
		String   nextMonthBeginTime = DateUtil.formatDateTime(DateUtil.beginOfMonth(dateTime));
		String   nextMonthEndTime   = DateUtil.formatDateTime(DateUtil.endOfMonth(dateTime));
		Map<Long, Integer> nextMonthExpireMap = new HashMap<>();
		for (List<Long> entIdList : CollUtil.split(entIds, SPLIT_SIZE)) {
			Map<Long, Integer> expireMap = analysisStatisticalService
					.summaryNextMonthExpireCount(entIdList, nextMonthBeginTime, nextMonthEndTime)
					.stream()
					.collect(Collectors.toMap(SummaryDeviceCountDto::getEntId, SummaryDeviceCountDto::getDeviceCount, (p, c) -> c));
			nextMonthExpireMap.putAll(expireMap);
		}
		return nextMonthExpireMap;
	}


	/**
	 * 计算未续费设备总量=客户待续费设备总量-客户当月已续费总量
	 * @param entIds 客户id
	 * @param waitRenewalMap 待续费map
	 * @param renewalMap 已续费map
	 * @return 未续费map
	 */
	private Map<Long, Integer> calculateNotRenewal (List<Long> entIds, Map<Long, Integer> waitRenewalMap, Map<Long, Integer> renewalMap) {

		Map<Long, Integer> notRenewalMap = new HashMap<>();
		for (Long entId : entIds) {
			Integer waitRenewal = waitRenewalMap.getOrDefault(entId, INTEGER_ZERO);
			if (waitRenewal.equals(INTEGER_ZERO)) {
				notRenewalMap.put(entId, INTEGER_ZERO);
				continue;
			}
			Integer renewal = renewalMap.getOrDefault(entId, INTEGER_ZERO);
			int result = Math.subtractExact(waitRenewal, renewal);
			notRenewalMap.put(entId, result > 0 ? result : INTEGER_ZERO);
		}
		return notRenewalMap;
	}

	/**
	 * 当月已续费设备总量=月初待续费设备在本月已续费的设备量
	 * @param currentMonthBeginTime 当月开始时间
	 * @param currentMonthEndTime 当月结束时间
	 * @return 当月已续费设备总量
	 */
	private Map<Long, Integer> summaryUserRenewal (List<Long> entIds,DateTime beginOfMonth, String currentMonthBeginTime, String currentMonthEndTime) {

		RemoteSummaryOrderDeviceReqDto reqDto = new RemoteSummaryOrderDeviceReqDto();
		reqDto.setCurrentMonthBeginTime(currentMonthBeginTime);
		reqDto.setCurrentMonthEndTime(currentMonthEndTime);
		reqDto.setEntIds(entIds);

		List<RemoteWaitRenewalDeviceReqDto> reqList = analysisStatisticalService
				.listWaitRenewalDeviceDetailByEntIds(entIds, beginOfMonth)
				.stream()
				.map(d -> new RemoteWaitRenewalDeviceReqDto().setEntId(d.getEntId()).setImei(d.getImei()))
				.collect(Collectors.toList());

		reqDto.setWaitRenewalDeviceReqDtoList(reqList.isEmpty() ? Collections.emptyList() : reqList);

		JsonResult<RemoteSummaryOrderDeviceVo> result = remoteSaasFunctionService.summaryOrderRenewedDeviceCount(reqDto);
		if (Objects.nonNull(result) && Objects.nonNull(result.getData())) {
			return result.getData().getGroupByEntId();
		}
		return entIds.stream().collect(Collectors.toMap(entId->entId, entId -> INTEGER_ZERO));
	}

	/**
	 * 客户当月待续费总量,获取1号现有的统计数据获取
	 *
	 * @param entIds       客户id
	 * @return 客户本月待续费设备量
	 */
	private Map<Long, Integer> getUserWaitRenewal (List<Long> entIds, DateTime current) {

		DateTime beginOfMonth = DateUtil.beginOfMonth(current);
		List<DeviceWaitRenewalDetail> waitRenewalDetailList = analysisStatisticalService.listWaitRenewalDeviceDetailByEntIds(entIds, beginOfMonth);
		return waitRenewalDetailList
				.stream()
				.collect(Collectors.groupingBy(DeviceWaitRenewalDetail::getEntId, Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));
	}

	/**
	 * 按客户维度 统计设备流失量
	 * key：entId  value:lossDeviceCount 设备流失量
	 */
	private Map<Long, Integer> summaryLossCountDeviceByEntIds (List<Long> entIds, DateTime current) {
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
		return analysisStatisticalService
				.summaryLossCountDeviceByEntIds(entIds, currentMonthBeginTime, currentMonthEndTime, twoMonthsAgoStartTime, twoMonthsAgoEndTime)
				.stream()
				.collect(Collectors.toMap(SummaryUserLossCountDto::getEntId, SummaryUserLossCountDto::getLossDeviceCount, (p, c) -> c));
	}
}