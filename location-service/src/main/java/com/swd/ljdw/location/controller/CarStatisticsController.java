package com.swd.ljdw.location.controller;

import com.swd.ljdw.api.feign.location.RemoteCarStatisticsService;
import com.swd.ljdw.api.pojo.location.statistics.RemoteCarStatisticsVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.service.fleet.CarStatusStatisticsReportService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 位置
 *
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "定位")
@RestController
@RequestMapping("/carStatistic")
@Slf4j
public class CarStatisticsController extends AbstractController implements RemoteCarStatisticsService {

    @Autowired
    private CarStatusStatisticsReportService carStatusStatisticsReportService;


    @Override
    @GetMapping("/updateFleetCarStatusById")
    public JsonResult<Void> updateFleetCarStatusById(@RequestParam String imei,@RequestParam String dataDt) {
        carStatusStatisticsReportService.updateFleetCarStatusById(imei, dataDt);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/saveFleetCarStatusById")
    public JsonResult<Void> saveFleetCarStatusById(@RequestBody RemoteCarStatisticsVo vo) {
        carStatusStatisticsReportService.saveFleetCarStatusById(vo);
        return JsonResponseUtil.succ();
    }

}