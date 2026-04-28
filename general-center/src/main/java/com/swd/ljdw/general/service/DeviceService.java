package com.swd.ljdw.general.service;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.general.entity.dto.mid.CarDto;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/28
 */
public interface DeviceService {
    CarDto getByImei(String imei);

    List<CarDto> getByCarIds(List<Long> carIdList);

    CarDto getByCarId(Long carId);
}
