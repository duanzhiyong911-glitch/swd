package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.RemoteDoorEventStatRes;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author lrk
 * @date 2025/11/26
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteDoorContactService.PATH)
public interface RemoteDoorContactService {
    String PATH = "/doorContact";

    @PostMapping("/listDoorEventStat")
    List<RemoteDoorEventStatRes> listDoorEventStat(@RequestParam("carIds") List<Long> carIds,
                                                   @RequestParam("startTime") String startTime,
                                                   @RequestParam("endTime") String endTime);

}
