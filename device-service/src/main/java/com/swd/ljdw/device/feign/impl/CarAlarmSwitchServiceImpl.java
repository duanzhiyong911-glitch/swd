package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmSwitchService;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchEditBatchByCarIdsDto;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchEditBatchDto;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchVo;
import com.swd.ljdw.api.pojo.alarm.GetByTypeAndCarIdsDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.CarAlarmSwitchConvertor;
import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;
import com.swd.ljdw.device.feign.CarAlarmSwitchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service("carAlarmSwitchService")  
public class CarAlarmSwitchServiceImpl implements CarAlarmSwitchService {  

	@Autowired
	private RemoteCarAlarmSwitchService remoteCarAlarmSwitchService;

	@Override
	public List<CarAlarmSwitchDto> getByCarId(Long carId) {
		JsonResult<List<CarAlarmSwitchVo>> jsonResult = remoteCarAlarmSwitchService.getByCarId(carId);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.map(CarAlarmSwitchConvertor.INSTANCE::remoteVoListToDtoList)
				.orElse(null);
	}

	@Override
	public CarAlarmSwitchDto getByCarIdAndType(Long carId, Integer type) {
		JsonResult<CarAlarmSwitchVo> jsonResult = remoteCarAlarmSwitchService.getByCarIdAndType(carId, type);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.map(CarAlarmSwitchConvertor.INSTANCE::remoteVoToDto)
				.orElse(null);
	}

	@Override
	public List<CarAlarmSwitchDto> getByTypeAndCarIds(List<Long> carIds, Integer type) {
		GetByTypeAndCarIdsDto dto = new GetByTypeAndCarIdsDto();
		dto.setCarIds(carIds);
		dto.setType(type);
		JsonResult<List<CarAlarmSwitchVo>> jsonResult = remoteCarAlarmSwitchService.getByTypeAndCarIds(dto);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.map(CarAlarmSwitchConvertor.INSTANCE::remoteVoListToDtoList)
				.orElse(Collections.emptyList());
	}

	@Override
	public void edit(CarAlarmSwitchDto carAlarmSwitch) {
		remoteCarAlarmSwitchService.edit(CarAlarmSwitchConvertor.INSTANCE.dtoToRemoteDto(carAlarmSwitch));
	}
	
	@Override
	public void editBatch(Long carId, List<CarAlarmSwitchDto> carAlarmSwitches) {
		CarAlarmSwitchEditBatchDto batchDto = new CarAlarmSwitchEditBatchDto();
		batchDto.setCarId(carId);
		batchDto.setSwitches(CarAlarmSwitchConvertor.INSTANCE.dtoListToRemoteDtoList(carAlarmSwitches));
		remoteCarAlarmSwitchService.editBatch(batchDto);
	}

	@Override
	public void editBatchByCarIds(List<Long> carIds, List<CarAlarmSwitchDto> switches) {
		CarAlarmSwitchEditBatchByCarIdsDto dto = new CarAlarmSwitchEditBatchByCarIdsDto();
		dto.setCarIds(carIds);
		dto.setSwitches(CarAlarmSwitchConvertor.INSTANCE.dtoListToRemoteDtoList(switches));
		remoteCarAlarmSwitchService.editBatchByCarIds(dto);
	}
	
	/**
	 * 验证报警开关值是否是日期集合
	 *
	 * @param value 前端传回的报警开关值
	 * @return 是否合法
	 */
    @Override
    public boolean checkValueIsTimeList(String value, String lang) {
		Assert.isNotBank(value, DetailedErrorType.PARAM_IS_NULL);
		// 转换为String数组，并逐个校验是否是时间格式
		String[] times = value.split(";");
		List<Map<String, LocalTime>> timeMapList = new ArrayList<>(); // 用于储存重叠时间段
		for (String timeSplit : times) {
			String[] time = timeSplit.split("-");
			if (Arrays.asList(time).size() != 2) {
				throw new BaseException(ErrorTranslateCode.INCORRECT_TIME_FORMAT);
			}
			String startTimeStr = time[0];
			String endTimeStr = time[1];
			// 校验是否符合 HH:mm
			ValidatorUtils.checkTimeFormat(startTimeStr, endTimeStr, lang);
			
			// 合规的时间，加入到map集合
			final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
			LocalTime startTime = LocalTime.parse(startTimeStr, TIME_FORMATTER);
			LocalTime endTime = LocalTime.parse(endTimeStr, TIME_FORMATTER);
			
			// 判断时间是否跨午夜，如果跨午夜，则切割成两个时间段存入集合
			if (startTime.isBefore(endTime)) {
				timeMapList.add(new HashMap<String, LocalTime>() {{
					put("startTime", startTime);
					put("endTime", endTime.minusNanos(1L));
				}});
			} else if (endTime.equals(LocalTime.MIN)) {
				timeMapList.add(new HashMap<String, LocalTime>() {{
					put("startTime", startTime);
					put("endTime", LocalTime.MAX);
				}});
			} else {
				timeMapList.add(new HashMap<String, LocalTime>() {{
					put("startTime", startTime);
					put("endTime", LocalTime.MAX);
				}});
				timeMapList.add(new HashMap<String, LocalTime>() {{
					put("startTime", LocalTime.MIN);
					put("endTime", endTime.minusNanos(1L));
				}});
			}
		}
		
		// 遍历集合
		for (int i = 0; i < timeMapList.size(); i++) {
			Map<String, LocalTime> timeMap1 = timeMapList.get(i);
			LocalTime startTime1 = timeMap1.get("startTime");
			LocalTime endTime1 = timeMap1.get("endTime");
			for (int j = i + 1; j < timeMapList.size(); j++) {
				Map<String, LocalTime> timeMap2 = timeMapList.get(j);
				LocalTime startTime2 = timeMap2.get("startTime");
				LocalTime endTime2 = timeMap2.get("endTime");
				// 判断时间是否重叠
				if (startTime1.isBefore(endTime2) && endTime1.isAfter(startTime2)) {
					throw new BaseException(ErrorTranslateCode.TIME_OVERLAP);
				}
			}
		}
		return true;
	}
    
    @Override
	public List<CarAlarmSwitchDto> getByCarIdV2(Long carId) {
		JsonResult<List<CarAlarmSwitchVo>> jsonResult = remoteCarAlarmSwitchService.getByCarIdV2(carId);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.map(CarAlarmSwitchConvertor.INSTANCE::remoteVoListToDtoList)
				.orElse(Collections.emptyList());
	}

}  