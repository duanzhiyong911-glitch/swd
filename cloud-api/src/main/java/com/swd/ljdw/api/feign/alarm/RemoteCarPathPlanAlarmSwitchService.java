package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.api.pojo.alarm.RemoteCarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.api.pojo.alarm.RemoteQueryIdsReq;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchAddOrUpdateDto;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/8/22
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteCarPathPlanAlarmSwitchService.PATH)
public interface RemoteCarPathPlanAlarmSwitchService {
    String PATH = "/carPathPlanAlarmSwitch";

    @GetMapping("/query")
    JsonResult<CarPathPlanAlarmVo> query(Long id);

    @DeleteMapping("/delete")
    JsonResult<Void> delete(@RequestParam("id") Long id);

    @DeleteMapping("/deleteBatch")
    JsonResult<Void> deleteBatch(@RequestBody Long[] ids);

    @PostMapping("/list/query")
    JsonResult<List<CarPathPlanAlarmVo>> queryList(@RequestBody CarPathPlanAlarmSwitchQueryDto dto);

    @PostMapping("/queryListFeign")
    JsonResult<List<CarPathPlanAlarmVo>> queryListFeign(@RequestBody RemoteCarPathPlanAlarmSwitchQueryDto dto);

    @PostMapping("/queryIds")
    JsonResult<Map<Long, CarPathPlanAlarmVo>> queryIds(@RequestBody RemoteQueryIdsReq req);

    @PostMapping("/add")
    JsonResult<Void> add(@RequestBody CarPathPlanAlarmSwitchAddOrUpdateDto dto);

    @PutMapping("/update")
    JsonResult<Void> update(@RequestBody CarPathPlanAlarmSwitchAddOrUpdateDto dto);

    @GetMapping("/queryApi")
    JsonResult<CarPathPlanAlarmVo> queryApi(@RequestParam("id") Long id);

}
