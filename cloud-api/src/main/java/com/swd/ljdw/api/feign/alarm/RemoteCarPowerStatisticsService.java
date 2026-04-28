package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsDto;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteCarPowerStatisticsService.PATH)
public interface RemoteCarPowerStatisticsService {

    String PATH = "/carPowerStatistics";

    /**
     * 单个设备充电统计
     * @return remoteCarPowerStatisticsVo
     */
    @PostMapping("/getCarPowerStatisticsByImei")
    JsonResult<List<RemoteCarPowerStatisticsVo>> getCarPowerStatisticsByImei(@RequestBody RemoteCarPowerStatisticsDto remoteCarPowerStatisticsDto);

}
