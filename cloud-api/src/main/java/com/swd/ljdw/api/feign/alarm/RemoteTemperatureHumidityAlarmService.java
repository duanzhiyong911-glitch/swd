package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;

/**
 * @Description RemoteAlarmStaService
 * @Author wangyi
 * @Date 2025-02-15
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteTemperatureHumidityAlarmService.PATH)
public interface RemoteTemperatureHumidityAlarmService {
    String PATH = "/tempHumidAlarm";
    
    @RequestMapping(value = "/queryAlarmDetail", method = {RequestMethod.POST})
    JsonResult<List<RemoteCarTempHumidAlarmDetailDto>> queryAlarmDetail(@RequestBody RemoteAlarmDetailReqDto carAlarmDTO);

}
