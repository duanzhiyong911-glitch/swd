package com.swd.ljdw.api.feign.location;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.location.statistics.RemoteCarStatisticsVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * The interface Remote positon service.
 *
 * @Description
 * @Author ZCone
 * @Since 2023 /8/23 14:43
 */
@FeignClient(name = ServiceName.LOCATION_SERVICE, path = RemoteCarStatisticsService.PATH)
public interface RemoteCarStatisticsService {

    /**
     * The constant PATH.
     */
    String PATH = "/carStatistic";


    @GetMapping("/updateFleetCarStatusById")
    JsonResult<Void> updateFleetCarStatusById(@RequestParam(value = "imei") String imei, @RequestParam(value = "dataDt") String dataDt);

    @PostMapping("/saveFleetCarStatusById")
    JsonResult<Void> saveFleetCarStatusById(@RequestBody RemoteCarStatisticsVo vo);
}
