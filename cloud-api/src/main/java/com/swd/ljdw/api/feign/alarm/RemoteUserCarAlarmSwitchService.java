package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.RemoteUserCarAlarmSwitchDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteEventCenterToastConfigReq;
import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitch;
import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitchVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author lrk
 * @date 2025/5/19
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteUserCarAlarmSwitchService.PATH)
public interface RemoteUserCarAlarmSwitchService {

    String PATH = "/userCarAlarmSwitch";

    @GetMapping(value = "/getUserVideoCarAlarmSwitchDtosFeign")
    JsonResult<List<RemoteUserCarAlarmSwitchDto>> getUserVideoCarAlarmSwitchDtosFeign();

    @RequestMapping(value = "/getByUserIdFeign", method = {RequestMethod.GET})
    JsonResult<List<UserCarAlarmSwitchVo>> getByUserIdFeign(@RequestParam("userId") Long userId);

    @PostMapping(value = "/update")
    JsonResult<Void> updateFeign(@RequestBody RemoteEventCenterToastConfigReq configReq);

    @RequestMapping(value = "/getAllByUserIdFeign", method = {RequestMethod.GET})
    JsonResult<List<UserCarAlarmSwitchVo>> getAllByUserId(@RequestParam("userId") Long userId);

    @RequestMapping(value = "/addOrUpdateFeign", method = {RequestMethod.POST})
    JsonResult<Void> addOrUpdateFeign(@RequestBody UserCarAlarmSwitch userCarAlarmSwitch);

    @RequestMapping(value = "/addOrUpdateBatch", method = {RequestMethod.GET})
    JsonResult<Void> addOrUpdateBatchFeign(@RequestParam("userId") Long userId,
                                      @RequestParam("openTypes") String openTypes,
                                      @RequestParam("closeTypes") String closeTypes);
}
