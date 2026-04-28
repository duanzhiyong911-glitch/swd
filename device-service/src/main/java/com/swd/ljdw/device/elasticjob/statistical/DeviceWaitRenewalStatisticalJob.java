package com.swd.ljdw.device.elasticjob.statistical;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserEnterpriseSimpleDto;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.ManuallyJobType;
import com.swd.ljdw.device.entity.dto.SummaryUserWaitRenewalDto;
import com.swd.ljdw.device.entity.po.statistical.DeviceMonthAnalysisStatistical;
import com.swd.ljdw.device.entity.po.statistical.DeviceWaitRenewalDetail;
import com.swd.ljdw.device.entity.po.statistical.DeviceWaitRenewalStatistical;
import com.swd.ljdw.device.handler.ManuallyJobFactory;
import com.swd.ljdw.device.handler.ManuallyJobHandler;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.statistical.DeviceAnalysisStatisticalService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 设备待续费数量统计
 * @author: yanliang
 * @create: 2025-05-21 15:22
 *
 * 国内 每个自然月1号23点40分触发执行
 * 国外 每月1号 10点20分 执行
 * 具体以nacos配置为准
 **/

@Slf4j
@Component
@CustomJob (cron = "${elasticJob.job.mau.renewal}", jobStrategy = JobStrategy.SIMPLE)
public class DeviceWaitRenewalStatisticalJob extends BaseSimpleJob implements ManuallyJobHandler {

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
	private DeviceAnalysisStatisticalService analysisStatisticalService;

	@Override
	protected void doExecute (ShardingContext shardingContext) {

		String jobParameter = shardingContext.getJobParameter();
		if (StringUtils.isNotBlank(jobParameter)) {
			log.info("设备待续费数量统计 job参数{}", jobParameter);
			manuallyTrigger(jobParameter);
			return;
		}


		log.info("设备待续费数量统计  设备待续费数据归档定时任务开始!");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		//待续费设备统计
		waitRenewalStatistical();

		stopWatch.stop();
		double durationInSeconds = stopWatch.getTotalTimeSeconds();
		log.info("设备待续费数量统计  设备待续费数据归档定时任务结束! 耗时：{} 秒", durationInSeconds);


		log.info("设备待续费数量统计  客户维度设备待续费数据归档定时任务开始!");
		stopWatch.start();

		userWaitRenewalStatistical();

		stopWatch.stop();
		double seconds = stopWatch.getTotalTimeSeconds();
		log.info("设备待续费数量统计  客户维度设备待续费数据归档定时任务结束! 耗时：{} 秒", seconds);

	}


	/**
	 * 统计 当月待续费设备数量
	 */
	public void waitRenewalStatistical () {
		//当月开始时间与结束时间
		DateTime current               = DateUtil.date();
		DateTime beginOfMonth          = DateUtil.beginOfMonth(current);
		String   currentMonthBeginTime = DateTimeUtil.getUTCTime(beginOfMonth);
		String   currentMonthEndTime   = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));

		//查询本月所有待续费设备
		List<String> waitRenewalDevices = analysisStatisticalService.listWaitRenewalDevice(currentMonthBeginTime, currentMonthEndTime);

		//待续费设备数量
		int waitRenewalCount = waitRenewalDevices.size();

		DeviceMonthAnalysisStatistical statistical = analysisStatisticalService.getMonthStatistical(beginOfMonth);
		if (Objects.isNull(statistical)) {
			statistical = new DeviceMonthAnalysisStatistical();
		} else {
			statistical.setUpdateTime(new Date());
		}
		statistical.setWaitRenewalCount(waitRenewalCount);
		statistical.setStatisticalDate(beginOfMonth);
		analysisStatisticalService.saveWaitRenewalStatistical(statistical);


		//查询本月已写入待续费的设备
		List<String> existWaitRenewalDevices = analysisStatisticalService.listWaitRenewalDeviceDetail(beginOfMonth);

		List<DeviceWaitRenewalDetail> waitRenewalDetailList = waitRenewalDevices
				.stream()
				.filter(imei -> ! existWaitRenewalDevices.contains(imei))
				.map(imei -> new DeviceWaitRenewalDetail().setEntId(-1L).setImei(imei).setType("0").setStatisticalDate(beginOfMonth))
				.collect(Collectors.toList());

		analysisStatisticalService.saveWaitRenewalDetail(waitRenewalDetailList);
	}

	/**
	 * 按配置客户维度统计 当月待续费设备数量
	 */
	public void userWaitRenewalStatistical () {

		//读取redis中的 客户账号配置
		Set<String> accounts = redisService.getSet(mauRedisUserKey);
		if (CollectionUtils.isEmpty(accounts)) {
			return;
		}

		List<String> accountsList = new ArrayList<>(accounts);
		JsonResult<List<RemoteUserEnterpriseSimpleDto>> userByAccounts = remoteUserService.getUserByAccounts(accountsList, 15);
		if (Objects.isNull(userByAccounts) || CollectionUtils.isEmpty(userByAccounts.getData())) {
			return;
		}
		//当月开始时间与结束时间
		DateTime current      = DateUtil.date();
		DateTime beginOfMonth = DateUtil.beginOfMonth(current);
		String   currentMonthBeginTime = DateTimeUtil.getUTCTime(beginOfMonth);
		String   currentMonthEndTime   = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));

		List<RemoteUserEnterpriseSimpleDto> userEnterpriseSimpleList = userByAccounts.getData();
		List<Long> entIds = userEnterpriseSimpleList.stream().map(RemoteUserEnterpriseSimpleDto::getEntId).distinct().collect(Collectors.toList());

		for (List<Long> batchEntIds : CollUtil.split(entIds, 2000)) {

			List<SummaryUserWaitRenewalDto> waitRenewalDevices = analysisStatisticalService.listWaitRenewalDeviceByEntIds(batchEntIds, currentMonthBeginTime, currentMonthEndTime);
			Map<Long, List<SummaryUserWaitRenewalDto>> waitRenewalGroupMap = waitRenewalDevices.stream().collect(Collectors.groupingBy(SummaryUserWaitRenewalDto::getEntId));

			//对应到每个entId 待续费设备数量
			Map<Long, Long> waitRenewalMap = waitRenewalGroupMap.entrySet().stream()
					.collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().stream().map(SummaryUserWaitRenewalDto::getImei).distinct().count()));

			Map<Long, DeviceWaitRenewalStatistical> existWaitRenewalMap = getWaitRenewalStatisticalList(batchEntIds, beginOfMonth);

			List<DeviceWaitRenewalStatistical> waitRenewalStatistical = userEnterpriseSimpleList.stream()
					.filter(user -> batchEntIds.contains(user.getEntId()))
					.map(user -> convertStatisticalDto(user, beginOfMonth, waitRenewalMap, existWaitRenewalMap))
					.collect(Collectors.toList());
			analysisStatisticalService.batchSaveUserWaitRenewalStatistical(waitRenewalStatistical);


			//查询客户已存在的待续费设备量
			List<DeviceWaitRenewalDetail> existWaitRenewalDevices = analysisStatisticalService.listWaitRenewalDeviceDetailByEntIds(batchEntIds, beginOfMonth);
			Set<String> existWaitRenewalSet = existWaitRenewalDevices.stream()
					.map(dto -> String.format("%s%s", dto.getEntId(), dto.getImei())).collect(Collectors.toSet());

			//过滤掉已经入库的待续费设备详情
			List<DeviceWaitRenewalDetail> waitRenewalDetailList = waitRenewalDevices
					.stream()
					.filter(dto -> ! existWaitRenewalSet.contains(String.format("%s%s", dto.getEntId(), dto.getImei())))
					.map(dto -> new DeviceWaitRenewalDetail()
							.setEntId(dto.getEntId())
							.setImei(dto.getImei())
							.setType("1")
							.setStatisticalDate(beginOfMonth)
							.setCreateTime(new Date()))
					.collect(Collectors.toList());

			analysisStatisticalService.saveWaitRenewalDetail(waitRenewalDetailList);

			clearList(waitRenewalDevices, existWaitRenewalDevices, existWaitRenewalSet, waitRenewalDetailList, waitRenewalStatistical);
			waitRenewalGroupMap.clear();
			waitRenewalMap.clear();
			existWaitRenewalMap.clear();
		}

		//释放
		clearList(userByAccounts.getData(), entIds);
	}

	public static void clearList (Collection<?>... lists) {

		for (Collection<?> list : lists) {
			list.clear();
		}
	}



	/**
	 * 获取已经存在的用户 待续费设备量
	 * @param entIds 企业id
	 * @param statisticalDate 统计日期
	 * @return 用户待续费设备Map
	 */
	private Map<Long, DeviceWaitRenewalStatistical> getWaitRenewalStatisticalList (List<Long> entIds, Date statisticalDate) {
		return analysisStatisticalService
				.getWaitRenewalStatisticalList(entIds, statisticalDate)
				.stream()
				.collect(Collectors.toMap(DeviceWaitRenewalStatistical::getEntId, o -> o, (p, c) -> p));
	}

	/**
	 * 转化dto
	 */
	private DeviceWaitRenewalStatistical convertStatisticalDto (RemoteUserEnterpriseSimpleDto simpleDto, Date beginOfMonth, Map<Long, Long> waitRenewalMap, Map<Long, DeviceWaitRenewalStatistical> existWaitRenewalMap) {

		DeviceWaitRenewalStatistical statistical = existWaitRenewalMap.getOrDefault(simpleDto.getEntId(), null);
		if (Objects.isNull(statistical)) {
			statistical = new DeviceWaitRenewalStatistical();
		} else {
			statistical.setUpdateTime(new Date());
		}
		statistical.setEntId(simpleDto.getEntId())
				.setWaitRenewalCount(waitRenewalMap.getOrDefault(simpleDto.getEntId(), 0L).intValue());
		statistical.setStatisticalDate(beginOfMonth);
		return statistical;
	}

	/**
	 * 获取当月待续费设备总量
	 * @param currentMonthBeginTime 当月开始时间
	 * @param currentMonthEndTime   当月结束时间
	 * @return 当月待续费设备总量
	 */
	private Integer summaryWaitRenewalCount (String currentMonthBeginTime, String currentMonthEndTime) {

		return analysisStatisticalService.summaryWaitRenewalCount(currentMonthBeginTime, currentMonthEndTime);
	}


	@Override
	public void manuallyTrigger (String extendField) {

		StopWatch stopWatch = new StopWatch();
		//待续费统计
		if (StringUtils.equals("0", extendField)) {
			log.info("手动执行设备待续费数量统计  设备待续费数据归档定时任务开始!");
			stopWatch.start();
			//待续费设备统计
			waitRenewalStatistical();
			stopWatch.stop();
			double durationInSeconds = stopWatch.getTotalTimeSeconds();
			log.info("手动执行设备待续费数量统计  设备待续费数据归档定时任务结束! 耗时：{} 秒", durationInSeconds);
		}

		//按客户维度待续费统计
		if (StringUtils.equals("1", extendField)) {
			log.info("手动执行设备待续费数量统计  客户维度设备待续费数据归档定时任务开始!");
			stopWatch.start();

			userWaitRenewalStatistical();

			stopWatch.stop();
			double seconds = stopWatch.getTotalTimeSeconds();
			log.info("手动执行设备待续费数量统计  客户维度设备待续费数据归档定时任务结束! 耗时：{} 秒", seconds);
		}
	}

	@Override
	public void afterPropertiesSet () {
		ManuallyJobFactory.registerManuallyJob(ManuallyJobType.WAIT.getJobType(), this);
	}
}
