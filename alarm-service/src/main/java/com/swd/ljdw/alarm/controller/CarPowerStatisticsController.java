package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.entity.dto.res.CarPowerStatisticsVo;
import com.swd.ljdw.alarm.service.CarPowerStatisticsService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.feign.alarm.RemoteCarPowerStatisticsService;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsDto;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zcone
 * @Description 这里是内部feign调用接口，实际充电统计前端访问入口是/alarm-service/position/carPowerStatistics
 */
@RestController
@RequestMapping(RemoteCarPowerStatisticsService.PATH)
public class CarPowerStatisticsController implements RemoteCarPowerStatisticsService {

    @Autowired
    private CarPowerStatisticsService carPowerStatisticsService;

    @Override
    @PostMapping("/getCarPowerStatisticsByImei")
    public JsonResult<List<RemoteCarPowerStatisticsVo>> getCarPowerStatisticsByImei(@RequestBody RemoteCarPowerStatisticsDto dto) {
        List<CarPowerStatisticsVo> carPowerStatisticsVoList = carPowerStatisticsService.getCarPowerStatisticsByImei(dto.getCarId(), dto.getStartTime(), dto.getEndTime(), dto.getMapType());
        return JsonResponseUtil.succ(BeanUtil.copyToList(carPowerStatisticsVoList, RemoteCarPowerStatisticsVo.class));
    }

}
