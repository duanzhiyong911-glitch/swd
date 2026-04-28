package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/22
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteCarAlarmSwitchService.PATH)
public interface RemoteCarAlarmSwitchService {
    String PATH = "/carAlarmSwitch";

    @PostMapping(value = "/getByCarId")
    JsonResult<List<CarAlarmSwitchVo>> getByCarId(@RequestParam("carId") Long carId);

    @GetMapping("/getByCarIdAndType")
    JsonResult<CarAlarmSwitchVo> getByCarIdAndType(@RequestParam("carId") Long carId, @RequestParam("type") Integer type);

    @PostMapping("/edit")
    JsonResult<Void> edit(@RequestBody CarAlarmSwitchDto carAlarmSwitchDto);

    @PostMapping("/editBatch")
    JsonResult<Void> editBatch(@RequestBody CarAlarmSwitchEditBatchDto carAlarmSwitchEditBatchDto);

    @PostMapping("/editBatchByCarIds")
    JsonResult<Void> editBatchByCarIds(@RequestBody CarAlarmSwitchEditBatchByCarIdsDto carAlarmSwitchEditBatchByCarIdsDto);

    @PostMapping("/getByTypeAndCarIds")
    JsonResult<List<CarAlarmSwitchVo>> getByTypeAndCarIds(@RequestBody GetByTypeAndCarIdsDto getByTypeAndCarIdsDto);

    @GetMapping("/getByCarIdV2")
    JsonResult<List<CarAlarmSwitchVo>> getByCarIdV2(@RequestParam("carId") Long carId);

    @PostMapping("/editApi")
    JsonResult<Void> editApi(@RequestParam("carId") Long carId,
                             @RequestParam(value = "overSpeedSwitch", required = false) Boolean overSpeedSwitch,
                             @RequestParam(value = "overSpeedValue", required = false) Double overSpeedValue,
                             @RequestParam(value = "carAlarmSwitchesStr", required = false) String carAlarmSwitchesStr);
}
