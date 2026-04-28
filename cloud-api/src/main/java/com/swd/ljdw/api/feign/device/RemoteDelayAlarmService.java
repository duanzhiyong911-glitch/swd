package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author xJh
 * @date 2025/7/14
 **/
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteDelayAlarmService.PATH)
public interface RemoteDelayAlarmService {

    String PATH = "/delay/alarm";


    @PostMapping(value = "/updateCarAlarmSwitchConfig")
    void updateCarAlarmSwitchConfig(@RequestBody CarAlarmSwitchDto carAlarmSwitchDto);
}
