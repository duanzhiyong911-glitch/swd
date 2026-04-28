package com.swd.ljdw.general.service.handler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmService;
import com.swd.ljdw.api.pojo.alarm.RemoteFenceAlarmDetailDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarAlarmVo;
import com.swd.ljdw.commons.constant.AlarmTypeEnum;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.feign.CarFenceAlarmService;
import com.swd.ljdw.general.feign.CarFenceService;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.MachineAlarmService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.service.MileageConvertService;
import com.swd.ljdw.general.util.BeanUtil;
import com.swd.ljdw.general.util.PositionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 导出处理类-围栏超速详单
 * @author: yanliang
 * @create: 2025-04-30 15:26
 **/

@Component
public class FenceSpeedingAlarmDetailStaHandler implements ExportHandler {
	@Resource
	private ExcelHeaderBuilderService excelHeaderBuilderService;
	@Resource
	private LanguageTransService languageTransService;
	@Resource
	private CarFenceService      carFenceService;
	@Resource
	private CarService           carService;
	@Resource
	private CarFenceAlarmService carFenceAlarmService;
	@Resource
	private MachineAlarmService   machineAlarmService;
	@Resource
	private MileageConvertService mileageConvertService;

	@Resource
	private RemoteCarAlarmService remoteCarAlarmService;

	@Override
	public int handleExportType () {

		return ExportTaskConstant.ExportType.ALARM_FENCE_SPEEDING_DETAIL;
	}

	@Override
	public ExportHandleResult handleExportTableHeadersAndData (ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
		// 处理筛选时间
		String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
		String endTime   = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
		// 根据用户里程设置获取速度单位 公里每小时km/h 或 英里每小时mph
		String speedUnit = mileageConvertService.getSpeedUnit(user.getUserId());
		/*导出标题,国际化*/
		String tableHeaders = excelHeaderBuilderService.getFenceSpeedingAlarmDetailTableHeaders(user, startTime, endTime, speedUnit);
		ExportHandleResult exportHandleResult = new ExportHandleResult();
		exportHandleResult.setTableHeaders(tableHeaders);
		exportHandleResult.setDataList(handleExportData(exportTask, exportTaskCar, user, speedUnit));
		return exportHandleResult;
	}

	/**
	 * 处理表数据
	 */
	private List<List<String>> handleExportData (ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, String speedUnit) {

		List<Integer>         fenceTypeEnLists = Collections.singletonList(AlarmTypeEnum.ALARM_114.getTranCode());
		Map<Integer, String>  translate        = languageTransService.translate(AlarmTypeEnum.TRANS_TYPE, fenceTypeEnLists, user.getLang());
		List<CarFenceAlarmVo> carFenceAlarmVos = fenceDetail(exportTask, exportTaskCar, user,speedUnit);
		return carFenceAlarmVos
				.stream()
				.map(alarm -> parseAlarmData(alarm, user, translate))
				.collect(Collectors.toList());
	}

	private List<String> parseAlarmData (CarFenceAlarmVo fenceAlarmVo, TokenUser user, Map<Integer, String> translate) {

		boolean      isLocal     = user.getLang().toUpperCase().contains("CN");
		//报表行数据
		List<String> rowItemList = new ArrayList<>();
		//序号
		rowItemList.add(String.valueOf(fenceAlarmVo.getXh()));
		rowItemList.add(fenceAlarmVo.getMachineName());
		rowItemList.add(fenceAlarmVo.getUserName());
		rowItemList.add(fenceAlarmVo.getFenceName());
		Integer tranCode = AlarmTypeEnum.convert(fenceAlarmVo.getAlarmType()).getTranCode();
		rowItemList.add(translate.getOrDefault(tranCode,""));
		String speed      = Objects.nonNull(fenceAlarmVo.getSpeed())&&!BigDecimal.ZERO.equals(fenceAlarmVo.getSpeed()) ? fenceAlarmVo.getSpeed().toPlainString(): "-";
		String speedLimit = Objects.nonNull(fenceAlarmVo.getSpeedLimit())&&!BigDecimal.ZERO.equals(fenceAlarmVo.getSpeedLimit()) ? fenceAlarmVo.getSpeedLimit().toPlainString() : "-";
		rowItemList.add(speed);
		rowItemList.add(speedLimit);
		String pointDt = DateTimeUtil.convertUtc0ToLocalTime(fenceAlarmVo.getPointDt(), user.getTimeZone(), user.getTimeScale());
		rowItemList.add(pointDt);
		String location = isLocal ? PositionUtil.getLocalPositionUrl(fenceAlarmVo.getLat(), fenceAlarmVo.getLon())
				: PositionUtil.getForeignPositionUrl(fenceAlarmVo.getLat(), fenceAlarmVo.getLon());
		rowItemList.add(location);
		return rowItemList;
	}

	public List<CarFenceAlarmVo> fenceDetail(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user,String speedUnit) {
		Long userId = user.getUserId();
		// 处理筛选时间
		String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
		String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());

		RemoteFenceAlarmDetailDto dto = new RemoteFenceAlarmDetailDto();
		dto.setFkId(userId);
		dto.setFkIdType(FkIdType.fromUserType(user.getUserType()));
		dto.setStartTime(startTime);
		dto.setEndTime(endTime);
		dto.setImei(exportTaskCar.getImei());
		dto.setAlarmTypes(Collections.singletonList(AlarmTypeEnum.ALARM_114.getAlarmType()));

		List<CarFenceAlarm> carFenceAlarms = carFenceAlarmService.findFenceAlarmsByPage(dto);
		return convert(carFenceAlarms, speedUnit);
	}

	private List<CarFenceAlarmVo> convert (List<CarFenceAlarm> carFenceAlarms, String speedUnit) {

		List<Long>     carFenceIds = carFenceAlarms.stream().map(CarFenceAlarm::getCarFenceId).distinct().collect(Collectors.toList());
		List<CarFence> carFences   = carFenceService.getByIds(carFenceIds);

		List<String> imeis = carFenceAlarms.stream().map(CarFenceAlarm::getImei).distinct().collect(Collectors.toList());

		List<CarUserDTO> carUsers = carService.listCarUserBatchByImei(imeis);

		Map<Long, CarFence> carFenceMap = Collections.emptyMap();
		if (CollectionUtils.isNotEmpty(carFences)) {
			carFenceMap = carFences.stream().collect(Collectors.toMap(CarFence::getCarFenceId, v -> v));
		}

		Map<String, CarUserDTO> carUserDTOMap = carUsers.stream().collect(Collectors.toMap(CarUserDTO::getImei, v -> v));

		List<CarFenceAlarmVo> result = new ArrayList<>();
		int xh = 1;
		for (CarFenceAlarm carFenceAlarm : carFenceAlarms) {
			CarUserDTO carUserDTO = carUserDTOMap.get(carFenceAlarm.getImei());
			CarFence   carFence   = carFenceMap.get(carFenceAlarm.getCarFenceId());
			if (Objects.isNull(carFence)) {
				continue;
			}
			BigDecimal speed         = null;
			String alarmId = new StringJoiner("#").add(carFenceAlarm.getFkId().toString()).add(carFenceAlarm.getAlarmTime()).add(carFenceAlarm.getAlarmType().toString()).toString();
			List<RemoteCarAlarmVo> remoteCarAlarmVos      = remoteCarAlarmService.getCarAlarmByAlarmIds(JSON.toJSONString(Collections.singletonList(alarmId))).getData();

			if (CollectionUtils.isNotEmpty(remoteCarAlarmVos)) {
				speed = convertSpeedByUnit(Optional.ofNullable(remoteCarAlarmVos.get(0)).map(s->new BigDecimal(s.getSpeed())).orElse(BigDecimal.ZERO), speedUnit);
			}
			BigDecimal speedLimit    = Optional.of(carFence).map(CarFence::getSpeedLimit).orElse(BigDecimal.ZERO);
			BigDecimal speedLimitInt = convertSpeedByUnit(speedLimit, speedUnit);
			String  name       = Optional.of(carFence).map(CarFence::getName).orElse(null);
			CarFenceAlarmVo vo = new CarFenceAlarmVo();
			BeanUtil.copyPropertiesIgnoreNull(carFenceAlarm, vo);
			vo.setXh(xh++);
			vo.setAlarmType(carFenceAlarm.getAlarmType());
			vo.setMachineName(carUserDTO.getMachineName());
			vo.setUserName(carUserDTO.getUserName());

			vo.setSpeed(speed);
			vo.setSpeedLimit(speedLimitInt);
			vo.setFenceName(name);
			result.add(vo);
		}
		return result;
	}

	private BigDecimal convertSpeedByUnit (BigDecimal speed, String unit) {

		BigDecimal convertResult;
		//长度单位为英里时 km/h转 英里
		if (! StringUtils.equals(unit, MileageConstant.KILOMETER_PER_HOUR)) {
			SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
			convertResult = speedConvertDTO.getSpeed().setScale(2, RoundingMode.FLOOR);
		} else {
			convertResult = speed.setScale(2, RoundingMode.FLOOR);
		}

		if (convertResult.stripTrailingZeros().scale() <= 0) {
			return convertResult.stripTrailingZeros();
		}
		return convertResult;
	}


}
