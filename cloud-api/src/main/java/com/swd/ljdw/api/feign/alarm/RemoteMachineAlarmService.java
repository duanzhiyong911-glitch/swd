package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.AlarmGroupByCar;
import com.swd.ljdw.api.pojo.alarm.api.CarAlarmDTO;
import com.swd.ljdw.api.pojo.alarm.api.MachineAlarm;
import com.swd.ljdw.api.pojo.alarm.api.QueryGroupByCarApiDto;
import com.swd.ljdw.commons.result.AjaxResult;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/8/22
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteMachineAlarmService.PATH)
public interface RemoteMachineAlarmService {
    String PATH = "/machineAlarm";

    @PostMapping("/getAlarmCountByCarIds")
    JsonResult<Integer> getAlarmCountByCarIds(@RequestBody GetAlarmCountByCarIdsDto getAlarmCountByCarIdsDto);

    @PostMapping("/getEventListPage")
    JsonResult<List<MachineAlarmVo>> getEventListPage(@RequestBody GetEventListPageDto getEventListPageDto);

    @PostMapping("/getEventList")
    JsonResult<List<MachineAlarmVo>> getEventList(@RequestBody GetEventListDto getEventListDto);

    @PostMapping("/staGroupAlarmTypeByCars")
    JsonResult<List<StaGroupAlarmTypeByCarsVo>> staGroupAlarmTypeByCars(@RequestBody StaGroupAlarmTypeByCarsDto staGroupAlarmTypeByCarsDto);

    /**
     * 获取事件总数
     * @param getEventListPageDto
     * @return 总数
     */
    @PostMapping("/getEventListTotal")
    JsonResult<Integer> getEventListTotal(@RequestBody GetEventListPageDto getEventListPageDto);

    @PostMapping("/queryDetail")
    JsonResult<List<MachineAlarmVo>> queryDetail(@RequestBody MachineAlarmQueryDetailDto dto);

    @PostMapping("/queryGroupByCar")
    JsonResult<List<RemoteAlarmGroupByCarVo>> queryGroupByCar(@RequestBody MachineAlarmQueryGroupByCarDto dto);

    @PostMapping("/queryGroupByDay")
    JsonResult<List<RemoteAlarmGroupByDayVo>> queryGroupByDay(@RequestBody MachineAlarmQueryGroupByDayDto dto);
    
    @PostMapping("/getExitCarIdsFeign")
    JsonResult<List<Long>> getExitCarIds(GetEventListPageDto reqDto);

    @PostMapping("/queryGroupByCarApi")
    JsonResult<List<AlarmGroupByCar>> queryGroupByCarApi(@RequestBody QueryGroupByCarApiDto queryGroupByCarApiDto);

    @PostMapping("/queryDetailApi")
    JsonResult<List<MachineAlarm>> queryDetailApi(@RequestBody CarAlarmDTO carAlarmDTO);
    
    @PostMapping("/staMachineAlarmByCarsAndType")
    JsonResult<List<MachineAlarmVo>> staMachineAlarmByCarsAndType(@RequestBody StaGroupAlarmTypeByCarsDto build);

    @GetMapping("/handleDriveOverViewFeign")
    JsonResult<AlarmDrivingStaVo> handleDriveOverViewFeign(@RequestParam("startTime") String startTime, @RequestParam("endTime") String endTime, @RequestParam("carId") Long carId);
}
