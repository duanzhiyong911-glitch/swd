package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.RemoteStealIntervals;
import com.swd.ljdw.api.pojo.alarm.StealIntervalsReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @Description RemoteStealIntervalsService
 * @Author wangyi
 * @Date 2024-11-02
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteStealIntervalsService.PATH)
public interface RemoteStealIntervalsService {
    
    String PATH = "/stealIntervals";
    
    @PostMapping(value = "/getStealIntervalsByImeiFeign")
    JsonResult<List<RemoteStealIntervals>> getStealIntervalsByImeiFeign(@RequestBody StealIntervalsReqDto dto);
}
