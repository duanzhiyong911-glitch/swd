package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.RemoteExportResDto;
import com.swd.ljdw.api.pojo.RemoteExportResListDto;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.CarAlarmDTO;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description RemoteAlarmStaService
 * @Author wangyi
 * @Date 2025-02-15
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteAlarmStaService.PATH)
public interface RemoteAlarmStaService {
    String PATH = "/alarmSta";
    
    @RequestMapping(value = "/queryDetailFeign", method = {RequestMethod.POST})
    JsonResult<List<MachineAlarmVo>> queryDetailFeign(@RequestBody CarAlarmDTO carAlarmDTO);
    
    @RequestMapping(value = "/queryGroupByCarFeign", method = {RequestMethod.POST})
    JsonResult<List<RemoteAlarmGroupByCarVo>> queryGroupByCarFeign(
            @RequestParam(value = "entId",required = false) Long entId,
            @RequestParam("startTime") String startTime,
            @RequestParam("endTime") String endTime,
            @RequestParam(value = "pageSize", defaultValue = "20", required = false) Integer pageSize,
            @RequestParam(value = "pageIndex", defaultValue = "1", required = false) Integer pageIndex,
            @RequestParam(value = "groupId", defaultValue = "0", required = false) Long groupId);

    @RequestMapping(value = "/routeDetailApi", method = {RequestMethod.POST})
    JsonResult<List<RemoteCarRouteAlarmVo>> routeDetailApi(@RequestBody RemoteCarPathPlanAlarmDTO carPathPlanAlarmDTO);

    @RequestMapping(value = "/queryGroupByCarExportFeign", method = {RequestMethod.GET})
    JsonResult<RemoteExportResDto> queryGroupByCarExportFeign(@RequestParam(value = "entId") Long entId,
                                                              @RequestParam(value = "groupId", defaultValue = "0", required = false) Long groupId,
                                                              @RequestParam(value = "startTime")String startTime,
                                                              @RequestParam(value = "endTime") String endTime,
                                                              @RequestParam(value = "alarmTypes")String alarmTypes);

    @GetMapping(value = "/queryGroupByDayFeign")
    JsonResult<List<AlarmGroupByDayVo>> queryGroupByDayFeign(@RequestParam(value = "carId") Long carId,
                                                        @RequestParam(value = "startTime") String startTime,
                                                        @RequestParam(value = "endTime") String endTime,
                                                        @RequestParam(value = "pageIndex", required = false, defaultValue = "1") Integer pageIndex,
                                                        @RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer pageSize);

    @RequestMapping(value = "/queryGroupByDayExportFeign", method = {RequestMethod.GET})
    JsonResult<RemoteExportResDto>  queryGroupByDayExportFeign(@RequestParam(value = "carId") Long carId,
                                                               @RequestParam(value = "startTime") String startTime,
                                                               @RequestParam(value = "endTime") String endTime,
                                                               @RequestParam(value = "alarmTypes") String alarmTypes);

    @RequestMapping(value = "/queryDetailExportFeign", method = {RequestMethod.GET})
    JsonResult<RemoteExportResListDto> queryDetailExportFeign(@RequestParam(value = "carId") Long carId,
                                                              @RequestParam(value = "startTime") String startTime,
                                                              @RequestParam(value = "endTime") String endTime,
                                                              @RequestParam(value = "alarmTypes") String alarmTypes);
}
