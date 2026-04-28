package com.swd.ljdw.device.service.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.device.entity.dto.CarBaseResDto;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarUtilService;
import com.swd.ljdw.device.service.DeviceService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service("carUtilService")  
public class CarUtilServiceImpl implements CarUtilService {
	@Autowired
	@Lazy
    private CarService carService;
	@Autowired
	private DeviceService deviceService;

	/**车辆id、IMEI哈希*/
	public static Map<Long,String> CARTD_IMEI_MAP=new ConcurrentHashMap<>((int)(10000/0.75+1));

	@Override
	public String getImeiByCarId(Long carId) {
		String imei= CARTD_IMEI_MAP.get(carId);
		if(imei==null){
			imei = carService.getImeiByCarId(carId);
			if(imei!=null){
				CARTD_IMEI_MAP.put(carId, imei);
			}else{
				throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
			}
		}
		return imei;
	}

	@Override
	public Map<Long, String> getImeisByCarIds(List<Long> carIds) {
		Map<Long, String> carIdAndImeiMap = Maps.newHashMap();
		if (CollectionUtils.isEmpty(carIds)){
			return carIdAndImeiMap;
		}
		List<Long> notInCacheIds = Lists.newArrayList();
		for (Long carId : carIds) {
//			String imei=CarConstant.carIdImeiMap.get(carId);
			String imei = this.getImeiByCarId(carId);
			if(StringUtils.isBlank(imei)){
				notInCacheIds.add(carId);
			} else {
				carIdAndImeiMap.put(carId, imei);
			}
		}
		if (CollectionUtils.isNotEmpty(notInCacheIds)){
			List<CarBaseResDto> carUserByCarIds = carService.getCarDtoByCarIds(notInCacheIds);
			if (CollectionUtils.isEmpty(carUserByCarIds) || carUserByCarIds.size() != notInCacheIds.size()){
				throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
			}
			carUserByCarIds.stream().forEach(resDto->{
				carIdAndImeiMap.put(resDto.getCarId(), resDto.getImei());
				CARTD_IMEI_MAP.put(resDto.getCarId(), resDto.getImei());
			});
		}
		return carIdAndImeiMap;
	}

	@Override
	public String getImeiByDeviceId(Long deviceId) {
		String imei= CARTD_IMEI_MAP.get(deviceId);
		if(imei==null){
			imei = deviceService.getImeiByDeviceId(deviceId);
			if(imei!=null){
				CARTD_IMEI_MAP.put(deviceId, imei);
			}else{
				throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
			}
		}
		return imei;
	}
}