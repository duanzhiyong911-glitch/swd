package com.swd.ljdw.location.controller.fleet;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.service.fleet.impl.CarStatusStatisticsJobHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

/**
 * 车队统计
 */
@RestController
@RequestMapping("/fleet")
public class FleetStatisticsController {


    @Autowired
    private CarStatusStatisticsJobHandler carStatusStatisticsJobHandler;


    @GetMapping("/fleetStateStatistics")
    public JsonResult<String> fleetStateStatistics() {
        carStatusStatisticsJobHandler.fleetStateStatistics();
        return JsonResponseUtil.succ("success");
    }

    @GetMapping("/singleCarStateStatistics")
    public JsonResult<String> singleCarStateStatistics(Long carId) {
        carStatusStatisticsJobHandler.singleCarStateStatistics(carId);
        return JsonResponseUtil.succ("success");
    }


    @PostMapping("/fleetStateStatisticsByTime")
    public JsonResult<String> fleetStateStatisticsByTime(@RequestBody HashMap<String, String> map) {
        String startTime = map.get("startTime");
        String endTime = map.get("endTime");
        String carId = map.get("carId");
        carStatusStatisticsJobHandler.fleetStateStatisticsByTime(Long.valueOf(carId), startTime, endTime);
        return JsonResponseUtil.succ("success");
    }



}