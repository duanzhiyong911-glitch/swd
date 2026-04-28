package com.swd.ljdw.device.service.statistical;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.SummaryDeviceCountDto;
import com.swd.ljdw.device.entity.dto.SummaryUserLossCountDto;
import com.swd.ljdw.device.entity.dto.SummaryUserWaitRenewalDto;
import com.swd.ljdw.device.entity.po.statistical.*;
import com.swd.ljdw.device.mapper.core.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 设备统计信息服务
 * @author: yanliang
 * @create: 2025-05-21 11:23
 **/
@Service
public class DeviceAnalysisStatisticalServiceImpl implements DeviceAnalysisStatisticalService {
	@Resource
	private CarDao carDao;
	@Resource
	private DeviceMonthAnalysisStatisticalMapper monthAnalysisStatisticalMapper;
	@Resource
	private DeviceWeekActiveStatisticalMapper weekActiveStatisticalMapper;
	@Resource
	private DeviceDayActiveStatisticalMapper dayActiveStatisticalMapper;
	@Resource
	private DeviceWaitRenewalStatisticalMapper waitRenewalStatisticalMapper;
	@Resource
	private DeviceSalesStatisticalMapper salesStatisticalMapper;
	@Resource
	private DeviceWaitRenewalStatisticalService waitRenewalStatisticalService;
	@Resource
	private DeviceSalesDeviceStatisticalService salesDeviceStatisticalService;
	@Resource
	private DeviceMonthlyStatisticalArchiveMapper monthlyStatisticalArchiveMapper;
	@Resource
	private DeviceRetentionRateStatisticalMapper  retentionRateStatisticalMapper;
	@Resource
	private DeviceRecallStatisticalMapper recallStatisticalMapper;
	@Resource
	private DeviceWaitRenewalDetailMapper deviceWaitRenewalDetailMapper;

	@Override
	public Integer summaryNewImportDevice (String monthStartTime, String monthEndTime) {

		if (StringUtils.isAnyBlank(monthStartTime, monthEndTime)) {
			return 0;
		}
		return carDao.summaryNewImportDevice(monthStartTime, monthEndTime);
	}

	@Override
	public List<Long> summaryNewImportCarIds (String monthStartTime, String monthEndTime) {
		if (StringUtils.isAnyBlank(monthStartTime, monthEndTime)) {
			return Collections.emptyList();
		}
		return carDao.summaryNewImportCarIds(monthStartTime,monthEndTime);
	}

	@Override
	public Integer summaryActiveDevice (String startTime, String endTime) {

		if (StringUtils.isAnyBlank(startTime, endTime)) {
			return 0;
		}
		return carDao.summaryActiveDevice(startTime, endTime);
	}

	@Override
	public Integer summaryLossCountDevice (String currentMonthBeginTime, String currentMonthEndTime, String lastMonthBeginTime, String lastMonthEndTime) {

		if (StringUtils.isAnyBlank(currentMonthBeginTime, currentMonthEndTime, lastMonthBeginTime, lastMonthEndTime)) {
			return 0;
		}
		return carDao.summaryLossCountDevice(currentMonthBeginTime,currentMonthEndTime,lastMonthBeginTime,lastMonthEndTime);
	}

	@Override
	public List<SummaryUserLossCountDto> summaryLossCountDeviceByEntIds (List<Long> entIds, String currentMonthBeginTime, String currentMonthEndTime, String lastMonthBeginTime, String lastMonthEndTime) {

		List<List<Long>>              entIdSplit           = CollUtil.split(entIds, 2000);
		List<SummaryUserLossCountDto> summaryLossCountList = new ArrayList<>();
		for (List<Long> split : entIdSplit) {
			summaryLossCountList.addAll(carDao.summaryLossCountDeviceByEntIds(split, currentMonthBeginTime, currentMonthEndTime, lastMonthBeginTime, lastMonthEndTime));
		}
		return summaryLossCountList;
	}


	@Override
	public DeviceMonthAnalysisStatistical getMonthAnalysisStatistical (DateTime currentMonthBeginDate) {

		return new LambdaQueryChainWrapper<>(monthAnalysisStatisticalMapper)
				.eq(DeviceMonthAnalysisStatistical::getStatisticalDate, currentMonthBeginDate)
				.last(" limit 1")
				.one();
	}

	@Override
	public List<SummaryUserWaitRenewalDto> getUserWaitRenewal (List<Long> entIds, String beginOfMonth) {

		List<SummaryUserWaitRenewalDto> summaryUserWaitRenewalList = new ArrayList<>();
		for (List<Long> ids : CollUtil.split(entIds, 1000)) {
			summaryUserWaitRenewalList.addAll(waitRenewalStatisticalMapper.getUserWaitRenewal(ids, beginOfMonth));
		}
		return summaryUserWaitRenewalList;
	}


	@Override
	public void saveMauAnalysisStatisticalData (DeviceMonthAnalysisStatistical monthAnalysisStatistical) {

		if (Objects.nonNull(monthAnalysisStatistical.getId())) {
			monthAnalysisStatisticalMapper.updateById(monthAnalysisStatistical);
			return;
		}
		monthAnalysisStatisticalMapper.insert(monthAnalysisStatistical);
	}

	@Override
	public Integer summaryWaitRenewalCount (String currentMonthBeginTime, String currentMonthEndTime) {

		return carDao.summaryWaitRenewalCount(currentMonthBeginTime, currentMonthEndTime);
	}

	@Override
	public List<String> listWaitRenewalDevice (String currentMonthBeginTime, String currentMonthEndTime) {

		return carDao.listWaitRenewalDevice(currentMonthBeginTime, currentMonthEndTime);
	}

	@Override
	public List<String> listWaitRenewalDeviceDetail (DateTime beginOfMonth) {

		List<DeviceWaitRenewalDetail> list = new LambdaQueryChainWrapper<>(deviceWaitRenewalDetailMapper)
				.eq(DeviceWaitRenewalDetail::getStatisticalDate, beginOfMonth)
				.eq(DeviceWaitRenewalDetail::getType, "0")
				.select(DeviceWaitRenewalDetail::getImei)
				.list();
		return list.stream().map(DeviceWaitRenewalDetail::getImei).collect(Collectors.toList());
	}

	@Override
	public List<DeviceWaitRenewalDetail> listWaitRenewalDeviceDetailByEntIds (List<Long> batchEntIds, DateTime beginOfMonth) {

		return new LambdaQueryChainWrapper<>(deviceWaitRenewalDetailMapper)
				.eq(DeviceWaitRenewalDetail::getStatisticalDate, beginOfMonth)
				.in(DeviceWaitRenewalDetail::getEntId, batchEntIds)
				.eq(DeviceWaitRenewalDetail::getType, "1")
				.select(DeviceWaitRenewalDetail::getImei, DeviceWaitRenewalDetail::getEntId)
				.list();
	}

	@Override
	public void saveWaitRenewalDetail (List<DeviceWaitRenewalDetail> waitRenewalDetailList) {

		if (CollectionUtils.isEmpty(waitRenewalDetailList)) {
			return;
		}
		deviceWaitRenewalDetailMapper.insertBatch(waitRenewalDetailList);
	}



	@Override
	public List<SummaryUserWaitRenewalDto> getUserEndOfMonthWaitRenewal (List<Long> entIds, String currentMonthBeginTime, String currentMonthEndTime) {

		return carDao.getUserEndOfMonthWaitRenewal(entIds, currentMonthBeginTime, currentMonthEndTime);
	}

	@Override
	public List<SummaryUserWaitRenewalDto> summaryUserWaitRenewalCount (List<Long> entIds, String currentMonthBeginTime, String currentMonthEndTime) {

		if (CollectionUtils.isEmpty(entIds)) {
			return Collections.emptyList();
		}
		List<List<Long>>                splitList = CollUtil.split(entIds, 1000);
		List<SummaryUserWaitRenewalDto> totalList = new ArrayList<>();
		for (List<Long> splitEntIds : splitList) {
			totalList.addAll(carDao.summaryUserWaitRenewalCount(splitEntIds, currentMonthBeginTime, currentMonthEndTime));
		}
		return totalList;
	}

	@Override
	public List<SummaryUserWaitRenewalDto> listWaitRenewalDeviceByEntIds (List<Long> batchEntIds, String currentMonthBeginTime, String currentMonthEndTime) {

		return carDao.listWaitRenewalDeviceByEntIds(batchEntIds, currentMonthBeginTime, currentMonthEndTime);
	}




	@Override
	public DeviceDayActiveStatistical getDuaStatisticalByDay (Date statisticalDate) {

		if (Objects.isNull(statisticalDate)) {
			return null;
		}
		return new LambdaQueryChainWrapper<>(dayActiveStatisticalMapper)
				.eq(DeviceStatisticalBase::getStatisticalDate, statisticalDate)
				.one();
	}

	@Override
	public DeviceWeekActiveStatistical getWauStatistical (int weekCount, Date statisticalDate) {

		return new LambdaQueryChainWrapper<>(weekActiveStatisticalMapper)
				.eq(DeviceWeekActiveStatistical::getWeekCount, weekCount)
				.eq(DeviceStatisticalBase::getStatisticalDate, statisticalDate)
				.one();
	}

	@Override
	public DeviceMonthAnalysisStatistical getMonthStatistical (Date statisticalDate) {

		return new LambdaQueryChainWrapper<>(monthAnalysisStatisticalMapper)
				.eq(DeviceStatisticalBase::getStatisticalDate, statisticalDate)
				.one();
	}

	@Override
	public List<DeviceWaitRenewalStatistical> getWaitRenewalStatisticalList (List<Long> entIds, Date statisticalDate) {
		List<DeviceWaitRenewalStatistical> totalList = new ArrayList<>();
		for (List<Long> ids : CollUtil.split(entIds, 1000)) {
			List<DeviceWaitRenewalStatistical> list = new LambdaQueryChainWrapper<>(waitRenewalStatisticalMapper)
					.in(DeviceWaitRenewalStatistical::getEntId, ids)
					.eq(DeviceStatisticalBase::getStatisticalDate, statisticalDate)
					.list();
			totalList.addAll(list);
		}
		return totalList;
	}

	@Override
	public List<DeviceSalesStatistical> getExistStatistical (List<Long> entIds, DateTime statisticalDate,Integer statisticalType) {

		List<DeviceSalesStatistical> totalList = new ArrayList<>();
		for (List<Long> ids : CollUtil.split(entIds, 1000)) {
			List<DeviceSalesStatistical> salesStatisticalList = new LambdaQueryChainWrapper<>(salesStatisticalMapper)
					.in(DeviceSalesStatistical::getEntId, ids)
					.eq(DeviceStatisticalBase::getStatisticalDate, statisticalDate)
					.eq(DeviceSalesStatistical::getStatisticalType, statisticalType)
					.list();
			totalList.addAll(salesStatisticalList);
		}
		return totalList;
	}


	@Override
	public void saveWaitRenewalStatistical (DeviceMonthAnalysisStatistical statistical) {
		if (Objects.nonNull(statistical.getId())) {
			monthAnalysisStatisticalMapper.updateById(statistical);
			return;
		}
		monthAnalysisStatisticalMapper.insert(statistical);
	}

	@Override
	public void saveDauAnalysisStatistical (DeviceDayActiveStatistical dayActiveStatistical) {

		if (Objects.nonNull(dayActiveStatistical.getId())) {
			dayActiveStatisticalMapper.updateById(dayActiveStatistical);
			return;
		}
		dayActiveStatisticalMapper.insert(dayActiveStatistical);
	}

	@Override
	public void saveWeekActiveStatistical (DeviceWeekActiveStatistical weekActiveStatistical) {

		if (Objects.nonNull(weekActiveStatistical.getId())) {
			weekActiveStatisticalMapper.updateById(weekActiveStatistical);
			return;
		}
		weekActiveStatisticalMapper.insert(weekActiveStatistical);
	}

	@Override
	public void batchSaveUserWaitRenewalStatistical (List<DeviceWaitRenewalStatistical> waitRenewalStatistical) {

		if (CollectionUtils.isEmpty(waitRenewalStatistical)) {
			return;
		}
		for (List<DeviceWaitRenewalStatistical> updateSplitList : CollUtil.split(waitRenewalStatistical, 1000)) {
			waitRenewalStatisticalService.saveOrUpdateBatch(updateSplitList);
		}
	}




	@Override
	public void batchSaveSalesDeviceStatistical (List<DeviceSalesStatistical> salesStatisticalList){
		if(CollectionUtils.isEmpty(salesStatisticalList)){
			return;
		}
		for (List<DeviceSalesStatistical> updates : CollUtil.split(salesStatisticalList, 1000)) {
			salesDeviceStatisticalService.saveOrUpdateBatch(updates);
		}
	}

	@Override
	public List<DeviceSalesStatistical> getDeviceSalesStatisticalList () {

		return new LambdaQueryChainWrapper<>(salesStatisticalMapper).list();
	}

	@Override
	public List<DeviceWaitRenewalStatistical> getUserWaitRenewal () {

		return new LambdaQueryChainWrapper<>(waitRenewalStatisticalMapper).list();

	}

	@Override
	public List<Long> summaryLossCarIds (String currentMonthBeginTime, String currentMonthEndTime, String lastMonthBeginTime, String lastMonthEndTime) {
		if (StringUtils.isAnyBlank(currentMonthBeginTime, currentMonthEndTime, lastMonthBeginTime, lastMonthEndTime)) {
			return Collections.emptyList();
		}
		return carDao.summaryLossCarIds(currentMonthBeginTime, currentMonthEndTime, lastMonthBeginTime, lastMonthEndTime);
	}

	@Override
	public void saveCarIdsArchive (List<Long> carIds, Date statisticalDate, Integer statisticalType) {
		List<DeviceMonthlyStatisticalArchive> archives = carIds.stream().map(id -> {
			DeviceMonthlyStatisticalArchive monthlyStatisticalArchive = new DeviceMonthlyStatisticalArchive();
			monthlyStatisticalArchive.setCarId(id);
			monthlyStatisticalArchive.setStatisticalDate(statisticalDate);
			monthlyStatisticalArchive.setStatisticalType(statisticalType);
			monthlyStatisticalArchive.setCreateTime(DateTimeUtil.getUTCDate());
			monthlyStatisticalArchive.setUpdateTime(DateTimeUtil.getUTCDate());
			return monthlyStatisticalArchive;
		}).collect(Collectors.toList());

		monthlyStatisticalArchiveMapper.batchInsert(archives);
	}

	@Override
	public List<String> getCarIccIdsByLastOnlineTime (String currentMonthBeginTime, String currentMonthEndTime, String twoMonthsAgoEndTime, Long entId) {

		if (StringUtils.isAnyBlank(currentMonthBeginTime, currentMonthEndTime, twoMonthsAgoEndTime)) {
			return Collections.emptyList();
		}
		return carDao.getCarIccIdsByLastOnlineTime(currentMonthBeginTime, currentMonthEndTime, twoMonthsAgoEndTime,entId);
	}

	@Override
	public List<Long> getDeviceMonthlyStatisticalArchiveByType (Date statisticalDate, Integer activeCarIdsArchiveType) {

		List<DeviceMonthlyStatisticalArchive> list = new LambdaQueryChainWrapper<>(monthlyStatisticalArchiveMapper)
				.eq(DeviceMonthlyStatisticalArchive::getStatisticalDate, statisticalDate)
				.eq(DeviceMonthlyStatisticalArchive::getStatisticalType, activeCarIdsArchiveType)
				.list();
		if (CollectionUtils.isEmpty(list)) {
			return Collections.emptyList();
		}
		return list.stream().map(DeviceMonthlyStatisticalArchive::getCarId).distinct().collect(Collectors.toList());
	}

	@Override
	public int countDeviceOnlineByTimeRange (List<Long> retentionCarIds, String beginTime, String endTime) {
		if(CollectionUtils.isEmpty(retentionCarIds)){
			return 0;
		}
		return carDao.countDeviceOnlineByTimeRange(retentionCarIds, beginTime, endTime);
	}

	@Override
	public void saveOrUpdateRetentionRates (List<DeviceRetentionRateStatistical> rateStatisticalList) {

		for (DeviceRetentionRateStatistical rateStatistical : rateStatisticalList) {
			DeviceRetentionRateStatistical exist = getRateStatistical(rateStatistical.getStatisticalDate(), rateStatistical.getPeriod());
			if (Objects.nonNull(exist)) {
				rateStatistical.setId(exist.getId());
				retentionRateStatisticalMapper.updateById(rateStatistical);
				continue;
			}
			retentionRateStatisticalMapper.insert(rateStatistical);
		}
	}

	@Override
	public void saveOrUpdateRecallStatistical (List<DeviceRecallStatistical> recallStatisticalList) {
		for (DeviceRecallStatistical recallStatistical : recallStatisticalList) {
			DeviceRecallStatistical exist = getRecallStatistical(recallStatistical.getStatisticalDate(), recallStatistical.getPeriod());
			if (Objects.nonNull(exist)) {
				recallStatistical.setId(exist.getId());
				recallStatisticalMapper.updateById(recallStatistical);
				continue;
			}
			recallStatisticalMapper.insert(recallStatistical);
		}
	}

	@Override
	public Integer summaryTotalDevice (List<Long> queryIds) {
		int total = 0;
		if (CollectionUtils.isEmpty(queryIds)) {
			return total;
		}
		for (List<Long> entIds : CollUtil.split(queryIds, 1000)) {
			Integer splitTotal = carDao.summaryTotalDevice(entIds);
			if (Objects.isNull(splitTotal)) {
				continue;
			}
			total += splitTotal;
		}
		return total;
	}

	@Override
	public List<SummaryDeviceCountDto> summaryOwnedDevice (List<Long> entIds) {

		if (CollectionUtils.isEmpty(entIds)) {
			return Collections.emptyList();
		}
		return carDao.summaryOwnedDevice(entIds);
	}

	@Override
	public List<SummaryDeviceCountDto> summaryMonthActiveCount (List<Long> entIds, String currentMonthBeginTime, String currentMonthEndTime) {

		if (CollectionUtils.isEmpty(entIds)) {
			return Collections.emptyList();
		}
		return carDao.summaryMonthActiveCount(entIds, currentMonthBeginTime, currentMonthEndTime);
	}

	@Override
	public List<SummaryDeviceCountDto> summaryNextMonthExpireCount (List<Long> entIds, String nextMonthBeginTime, String nextMonthEndTime) {

		return carDao.summaryNextMonthExpireCount(entIds, nextMonthBeginTime, nextMonthEndTime);
	}

	public DeviceRecallStatistical getRecallStatistical (Date statisticalDate, Integer period) {

		return new LambdaQueryChainWrapper<>(recallStatisticalMapper)
				.eq(DeviceRecallStatistical::getStatisticalDate, statisticalDate)
				.eq(DeviceRecallStatistical::getPeriod, period)
				.orderByDesc(DeviceRecallStatistical::getCreateTime)
				.last(" limit 1")
				.one();
	}

	public DeviceRetentionRateStatistical getRateStatistical (Date statisticalDate, Integer period) {

		return new LambdaQueryChainWrapper<>(retentionRateStatisticalMapper)
				.eq(DeviceRetentionRateStatistical::getStatisticalDate, statisticalDate)
				.eq(DeviceRetentionRateStatistical::getPeriod, period)
				.orderByDesc(DeviceRetentionRateStatistical::getCreateTime)
				.last(" limit 1")
				.one();
	}
}
