package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.alarm.RemoteCarPowerStatisticsService;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsDto;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.CarPowerStatisticsVo;
import com.swd.ljdw.general.feign.CarPowerStatisticsService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class CarPowerStatisticsServiceImpl implements CarPowerStatisticsService {

    @Autowired
    private RemoteCarPowerStatisticsService remoteCarPowerStatisticsService;

    @Override
    public List<CarPowerStatisticsVo> getCarPowerStatisticsByImei(Long carId, String startTime, String endTime, Integer mapType) {
        RemoteCarPowerStatisticsDto remoteCarPowerStatisticsDto = new RemoteCarPowerStatisticsDto(carId, startTime, endTime, mapType);
        JsonResult<List<RemoteCarPowerStatisticsVo>> carPowerStatisticsByImei = remoteCarPowerStatisticsService.getCarPowerStatisticsByImei(remoteCarPowerStatisticsDto);
        return Optional.ofNullable(carPowerStatisticsByImei)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, CarPowerStatisticsVo.class))
                .orElse(null);
    }

}
