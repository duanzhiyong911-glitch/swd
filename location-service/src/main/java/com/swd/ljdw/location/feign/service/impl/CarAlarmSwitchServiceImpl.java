package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmSwitchService;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.convertor.CarAlarmSwitchConvertor;
import com.swd.ljdw.location.feign.dto.CarAlarmSwitchDto;
import com.swd.ljdw.location.feign.service.CarAlarmSwitchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CarAlarmSwitchServiceImpl implements CarAlarmSwitchService {

    @Autowired
    private RemoteCarAlarmSwitchService carAlarmSwitchService;
    @Override
    public CarAlarmSwitchDto getByCarIdAndType(Long carId, Integer type) {
        JsonResult<CarAlarmSwitchVo> jsonResult = carAlarmSwitchService.getByCarIdAndType(carId, type);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarAlarmSwitchConvertor.INSTANCE::voToDto)
                .orElse(null);
    }
}
