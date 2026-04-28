package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.device.RemoteGroupByCarSta;
import com.swd.ljdw.api.pojo.device.RemotePositionArchive;
import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverview;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.commons.constant.PointTypeGroupConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.convertor.CarConvertor;
import com.swd.ljdw.device.convertor.GroupByCarStaConvertor;
import com.swd.ljdw.device.convertor.PositionConvertor;
import com.swd.ljdw.device.entity.dto.ArchiveTimeDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.pojo.CarInfoMsg;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.TerminalStatus;
import com.swd.ljdw.device.entity.pojo.business.MileageDto;
import com.swd.ljdw.device.entity.pojo.carTask.CarTaskDto;
import com.swd.ljdw.device.entity.pojo.simcards.GetCarNoResp;
import com.swd.ljdw.device.entity.pojo.statussta.GroupByCarSta;
import com.swd.ljdw.device.entity.pojo.statussta.MileageDaySta;
import com.swd.ljdw.device.service.CarInfoHandler;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.PositionService;
import com.swd.ljdw.device.service.TerminalCacheService;
import com.swd.ljdw.device.util.DistanceStaUtil;
import com.swd.ljdw.device.util.HistoryFilterUtil;
import com.swd.ljdw.device.util.HttpUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service("positionService")
public class PositionServiceImpl implements PositionService {

	@Autowired
	private RemotePositionService remotePositionService;
	@Autowired
	private TerminalCacheService terminalCacheService;
	@Autowired
	private CarService carService;
	@Autowired(required = false)
	private List<CarInfoHandler> carInfoHandlerList;

	/**
	 * 车辆信息处理器
	 * 通过{@link PositionServiceImpl#postConstruct()}初始化
	 */
	private Map<String, CarInfoHandler> carInfoHandlerMap;

	@PostConstruct
	private void postConstruct() {
		initCarInfoHandlerMap();
	}

	private void initCarInfoHandlerMap() {
		if(CollectionUtils.isEmpty(carInfoHandlerList)) {
			carInfoHandlerMap = Collections.emptyMap();
			return;
		}

		Map<String, CarInfoHandler> tempMap = new HashMap<>(carInfoHandlerList.size());
		for (CarInfoHandler carInfoHandler : carInfoHandlerList) {
			String infoType = carInfoHandler.handleInfo();
			CarInfoHandler usedCarInfoHandler = tempMap.putIfAbsent(infoType, carInfoHandler);
			if (Objects.nonNull(usedCarInfoHandler)) {
				log.warn("车辆{}信息存在不同处理：已使用{}，未使用{}", infoType, usedCarInfoHandler, carInfoHandler);
			}
		}
		carInfoHandlerMap = Collections.unmodifiableMap(tempMap);
	}

	@Override
	public List<Position> getByImeiAndTime(String imei, String startTime, String endTime, Integer mapType) {
		JsonResult<List<PositionDto>> jsonResult = remotePositionService.getByImeiAndTime(imei, startTime, endTime, mapType);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.map(PositionConvertor.INSTANCE::remoteDtoListToDtoList)
				.orElse(Collections.emptyList());
	}

	@Override
	public Integer getTodayMileage(Long carId, Integer timeZoneSecond){
		JsonResult<Integer> jsonResult = remotePositionService.getTodayMileage(carId, timeZoneSecond);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(0);
	}

	@Override
	public void deleteByImei(String imei) {
		remotePositionService.deleteByImei(imei);
	}

	@Override
	public void iccidHandle(TerminalStatus terStatus) {
		if (terStatus.getIccid() != null) {
			terIccidHandle(terStatus);
		}
	}

	private void terIccidHandle(TerminalStatus terStatus) {
		String imei = terStatus.getImei();
		String iccid = terStatus.getIccid();
		// iccid和之前一致时，则不走cmp平台查询更新
		String iccIdCache = terminalCacheService.getIccIdByImei(imei);
		if (StringUtil.isNotBlank(iccIdCache) && Objects.equals(iccIdCache, iccid)) {
			return;
		}
		String url = "http://api.simcards.cn/OpenApi/GetCardNo?UserName=ljdw&ICCID=" + iccid;
		GetCarNoResp getCarNoResp = HttpUtil.postJson(url, null, GetCarNoResp.class);
		if (Objects.isNull(getCarNoResp)) {
			return;
		}

		CarDto car = new CarDto();
		car.setImei(imei);
		car.setIccid(iccid);

		Integer code = getCarNoResp.getCode();
		if (Objects.nonNull(code) && code == 0) {//0 success
			car.setSimNO(StringUtil.isNotBlank(getCarNoResp.getData()) ? getCarNoResp.getData() : "-1");
		}
		terminalCacheService.updateIccidAndSim(car);
		carService.updateCardInfoByImei(car);
	}

	@Override
	public void carInfoHandle(CarInfoMsg carInfoMsg) {
		String imei = carInfoMsg.getImei();
		Map<String, String> carInfoMap = carInfoMsg.getCarInfoMap();
		carInfoMap.forEach((key, value) -> carInfoHandlerMap.getOrDefault(key, CarInfoHandler.DEFAULT).handle(imei, value, carInfoMsg.getDateTime()));
	}

    @Override
    public void getArchiveOverviewData(List<Long> carIds, Map<Long, CarTaskDto> imeiMap, List<String> imeis, String startTime, String endTime) {
		if (CollectionUtils.isEmpty(carIds)) {
			return;
		}

		ArchiveTimeDto timeDto = getSegmentArchiveTime(startTime, endTime);
		/**停车统计*/
		List<GroupByCarSta> stopGroupByCarStas = new ArrayList<>();
		/**里程统计*/
		List<GroupByCarSta> mileageGroupByCarStas = new ArrayList<>();
		/**超速统计*/
		List<GroupByCarSta> overSpeedGroupByCarStas = new ArrayList<>();

		if (StringUtil.isNotBlank(timeDto.getAfterArchiveStart())) {
			String afterArchiveStart = timeDto.getAfterArchiveStart();
			String afterArchiveEnd = timeDto.getAfterArchiveEnd();
			List<GroupByCarSta> mileageAndStopCountSta = getMileageImeiSta(imeis, afterArchiveStart, afterArchiveEnd);
			mileageGroupByCarStas.addAll(mileageAndStopCountSta);
			stopGroupByCarStas.addAll(mileageAndStopCountSta);
			overSpeedGroupByCarStas.addAll(getOverSpeedGroupByImei(imeis, afterArchiveStart, afterArchiveEnd));
		}

		int initialCapacity = (int) (carIds.size() / 0.75) + 1;
		Map<String, Integer> imeiMileageMap = new HashMap<>(initialCapacity);
		for (GroupByCarSta mileage : mileageGroupByCarStas) {
			String key = mileage.getImei();
			if (imeiMileageMap.containsKey(key)) {
				imeiMileageMap.put(key, imeiMileageMap.get(key) + mileage.getMileage());

			} else {
				imeiMileageMap.put(key, mileage.getMileage());
			}
		}

		Map<String, Integer> imeiStopMap = new HashMap<>(initialCapacity);
		for (GroupByCarSta stop : stopGroupByCarStas) {
			String key = stop.getImei();
			if (imeiStopMap.containsKey(key)) {
				imeiStopMap.put(key, imeiStopMap.get(key) + stop.getStopCount());
			} else {
				imeiStopMap.put(key, stop.getStopCount());
			}
		}

		Map<String, Integer> imeiOverSpeedMap = new HashMap<>(initialCapacity);
		for (GroupByCarSta speed : overSpeedGroupByCarStas) {
			String key = speed.getImei();
			if (imeiOverSpeedMap.containsKey(key)) {
				imeiOverSpeedMap.put(key, imeiOverSpeedMap.get(key) + speed.getOverSpeedCount());
			} else {
				imeiOverSpeedMap.put(key, speed.getMileage());
			}
		}

		//2. In the interval
		Map<Long, RemotePositionArchive> archiveMap = new HashMap<>(initialCapacity);
		String archiveStartTime = DateTimeUtil.getUTCTimeByTimeZone(-8 * 3600, timeDto.getArchiveStartTime());
		String archiveEndTime = DateTimeUtil.getUTCTimeByTimeZone(-8 * 3600, timeDto.getArchiveEndTime());
		List<RemotePositionArchive> positionArchives = getArchiveByImeis(imeis, archiveStartTime, archiveEndTime);
		for (RemotePositionArchive archive : positionArchives) {
			Long key = archive.getCarId();
			if (archiveMap.containsKey(key)) {
				RemotePositionArchive positionArchive = archiveMap.get(key);
				positionArchive.setMileages(archive.getMileages() + positionArchive.getMileages());
				positionArchive.setStops(archive.getStops() + positionArchive.getStops());
				positionArchive.setSpeeds(archive.getSpeeds() + positionArchive.getSpeeds());
			} else {
				archiveMap.put(key, archive);
			}
		}

		boolean isExistReal = !imeiMileageMap.isEmpty();

		/**组装数据*/
		for (Long carId : carIds) {
			CarTaskDto carTaskDto = imeiMap.get(carId);
			StatusStaOverview overview = carTaskDto.getStatusStaOverview();

			//archive data
			RemotePositionArchive archive = archiveMap.get(carId);
			if (archive != null) {
				overview.setStopCount(overview.getStopCount() + archive.getStops());
				overview.setOverSpeedCount(overview.getOverSpeedCount() + archive.getSpeeds());
				overview.setMileage(overview.getMileage() + archive.getMileages());
			}

			if (isExistReal) {
				String imei = carTaskDto.getImei();
				Integer mileageCount = imeiMileageMap.get(imei);
				Integer stopCount = imeiStopMap.get(imei);
				Integer overSpeedCount = imeiOverSpeedMap.get(imei);
				if (mileageCount != null) {
					overview.setMileage(overview.getMileage() + mileageCount);
				}
				if (stopCount != null) {
					overview.setStopCount(overview.getStopCount() + stopCount);
				}
				if (overSpeedCount != null) {
					overview.setOverSpeedCount(overview.getOverSpeedCount() + overSpeedCount);
				}
			}
		}
	}

	private List<RemotePositionArchive> getArchiveByImeis(List<String> imeis, String archiveStartTime, String archiveEndTime) {
		JsonResult<List<RemotePositionArchive>> result = remotePositionService.getArchiveByImeisFeign(imeis, archiveStartTime, archiveEndTime);
		return Optional.ofNullable(result)
				.map(JsonResult::getData)
				.orElse(Collections.emptyList());
	}

	@Override
	public List<GroupByCarSta> getOverSpeedGroupByImei(List<String> imeis, String afterArchiveStart, String afterArchiveEnd) {
		JsonResult<List<RemoteGroupByCarSta>> result = remotePositionService.getOverSpeedGroupByImeiFeign(imeis, afterArchiveStart, afterArchiveEnd);
		return Optional.ofNullable(result)
				.map(JsonResult::getData)
				.map(GroupByCarStaConvertor.INSTANCE::remoteList2Local)
				.orElse(Collections.emptyList());
	}

	@Override
	public List<GroupByCarSta> getMileageImeiSta(List<String> imeis, String afterArchiveStart, String afterArchiveEnd) {
		JsonResult<List<RemoteGroupByCarSta>> result = remotePositionService.getMileageImeiStaFeign(imeis, afterArchiveStart, afterArchiveEnd);
		return Optional.ofNullable(result)
				.map(JsonResult::getData)
				.map(GroupByCarStaConvertor.INSTANCE::remoteList2Local)
				.orElse(Collections.emptyList());
	}

	@Override
	public List<GroupByCarSta> mileageImeiSta(List<PositionDto> positionsDB) {
		JsonResult<List<RemoteGroupByCarSta>> result = remotePositionService.mileageImeiStaFeign(positionsDB);
		return Optional.ofNullable(result)
				.map(JsonResult::getData)
				.map(GroupByCarStaConvertor.INSTANCE::remoteList2Local)
				.orElse(Collections.emptyList());
	}

	@Override
	public Integer getByImeiAndTimeCount(String imei, String startTime, String endTime, Integer mapType) {
		JsonResult<Integer> result = remotePositionService.getByImeiAndTimeCountFeign(imei, startTime, endTime, mapType);
		return Optional.ofNullable(result)
				.map(JsonResult::getData)
				.orElse(0);
	}

	@Override
	public List<PositionDto> getSeqPageByImeiAndTime(String imei, String startTime, String endTime, Integer mapBaidu, Integer offset, Integer pageSize) {
		JsonResult<List<PositionDto>> result = remotePositionService.getSeqPageByImeiAndTimeFeign(imei, startTime, endTime, mapBaidu, offset, pageSize);
		return Optional.ofNullable(result)
				.map(JsonResult::getData)
				.orElse(Collections.emptyList());
	}

	private ArchiveTimeDto getSegmentArchiveTime(String startTime, String endTime) {
		ArchiveTimeDto timeDto = new ArchiveTimeDto();
		if (StringUtil.isBlank(startTime) || StringUtil.isBlank(endTime)) {
			return timeDto;
		}
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);

		Date startDate = DateTimeUtil.StringToDateTime(startTime);
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(startDate);

		// 设置固定整小时段
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		String archiveStartTime = sdf.format(calendar.getTime());
		timeDto.setArchiveStartTime(archiveStartTime);

		String nowTime = DateTimeUtil.getUTCNowTime();
		Date archiveDate = DateTimeUtil.addAndInitLastTimeDate(nowTime, -1, Calendar.DATE);

		Date endDate = DateTimeUtil.StringToDateTime(endTime);
		if (endDate.getTime() == archiveDate.getTime()) {
			//无右区分段时间
			timeDto.setArchiveEndTime(endTime);
		} else if (endDate.getTime() < archiveDate.getTime()) {
			//归档右侧-左区
			calendar.setTime(endDate);
			int archiveLeftMinute = calendar.get(Calendar.MINUTE);
			if (archiveLeftMinute != 0) {
				//可能为 xx:59：59
				calendar.set(Calendar.MINUTE, 0);
				calendar.set(Calendar.SECOND, 0);

				//切割点
				String IntervalTime = sdf.format(calendar.getTime());
				if (archiveLeftMinute == 59) {
					timeDto.setArchiveEndTime(IntervalTime);
				} else {

					timeDto.setAfterArchiveStart(IntervalTime);
					timeDto.setAfterArchiveEnd(endTime);

					calendar.add(Calendar.HOUR_OF_DAY, -1);
					String archiveEndTime = sdf.format(calendar.getTime());
					timeDto.setArchiveEndTime(archiveEndTime);
				}
			} else {
				timeDto.setArchiveEndTime(endTime);
			}
		} else {
			//3. right area
			String archiveEndTime = sdf.format(archiveDate);
			timeDto.setArchiveEndTime(archiveEndTime);
			//大于1秒才做统计
			if (endDate.getTime() - archiveDate.getTime() > 1000) {
				timeDto.setAfterArchiveStart(archiveEndTime);
				timeDto.setAfterArchiveEnd(endTime);
			}
		}
		return timeDto;
	}

	/**
	 * 获取油量统计
	 * 2021-12-06 modify by zzc 与里程回放逻辑保持一致
	 *
	 * @param
	 * @return
	 * @Author: saiuna
	 * @date 2020/11/5 17:43
	 */
	private List<MileageDaySta> getMileageDaySta(MileageDto mileageDto, Car car) {
		List<Position> positionDB = getByImeiAndTime(mileageDto.getImei(), mileageDto.getStartTime(), mileageDto.getEndTime(), null);
		positionDB = HistoryFilterUtil.filterPositionByPointType(positionDB, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		List<Position> trackPositions = HistoryFilterUtil.filterPosition(Boolean.TRUE, CarConvertor.INSTANCE.saveDtoFromPo(car), positionDB, 180L, false);
		return DistanceStaUtil.getMileageDaySta(trackPositions, mileageDto);
	}
}