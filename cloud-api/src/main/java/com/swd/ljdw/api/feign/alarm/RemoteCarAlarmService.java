package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.*;
import com.swd.ljdw.commons.pojo.TokenUser;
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
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteCarAlarmService.PATH)
public interface RemoteCarAlarmService {

    String PATH = "/carAlarm";

    @PostMapping("/pageCount")
    JsonResult<Integer> pageCount(@RequestBody CarAlarmPageCountDto carAlarmPageCountDto);

    @PostMapping("/pageCountOne")
    JsonResult<Integer> pageCountOne(@RequestBody CarAlarmPageCountDto carAlarmPageCountDto);

    @PostMapping("/staByAlarmTypeApi")
    JsonResult<List<AlarmCountVo>> staByAlarmTypeApi(@RequestBody CarAlarmStaByAlarmTypeDto carAlarmStaByAlarmTypeDto);

    @PostMapping("/getUnReadAlarm")
    JsonResult<List<ActivityUserMsgDigestVo>> getUnReadAlarm(@RequestBody GetUnReadAlarmDto getUnReadAlarmDto);

    @PostMapping("/updateReadByIdsBatch")
    JsonResult<Void> updateReadByIdsBatch(@RequestBody UpdateReadByIdsBatchDto updateReadByIdsBatchDto);

    @PostMapping("/updateAllReadByUser")
    JsonResult<Void> updateAllReadByUser(@RequestBody UpdateAllReadByUserDto updateAllReadByUserDto);

    @PostMapping("/deleteByIdsBatch")
    JsonResult<Void> deleteByIdsBatch(@RequestBody DeleteByIdsBatchDto deleteByIdsBatchDto);

    @PostMapping("/deleteAllByUser")
    JsonResult<Void> deleteAllByUser(@RequestBody DeleteAllByUserDto deleteAllByUserDto);

    @GetMapping("/getPowerOffAndDismantleCount")
    JsonResult<Integer> getPowerOffAndDismantleCount(@RequestParam("entId") Long entId, @RequestParam("carId") Long carId);

    @PostMapping("/getCarAlarmRecord")
    JsonResult<List<RemoteS711LAlarmVo>> getCarAlarmRecord(@RequestBody RemoteS711LAlarmDto alarmDto);

    @PostMapping("/getNotReadByUserPageApi")
    JsonResult<List<CarAlarm>> getNotReadByUserPageApi(@RequestBody GetNotReadByUserPageDto dto);

    @PostMapping("/getNotReadByUserCarIdApi")
    JsonResult<List<CarAlarm>> getNotReadByUserCarIdApi(@RequestBody TokenUser user, @RequestParam("carId") Long carId, @RequestParam(value = "mapType", required = false) Integer mapType);
    
    @GetMapping("/getNotReadByUserFeign")
    JsonResult<List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm>> getNotReadByUserFeign(@RequestParam(value = "topSize", required = false) Integer topSize,
                                                                                     @RequestParam(value = "mapType", required = false) Integer mapType,
                                                                                     @RequestParam(value = "focus", required = false) Boolean focus,
                                                                                     @RequestParam(value = "alarmTypes", required = false) String alarmTypes,
                                                                                     @RequestParam(value = "targetUserId") Long targetUserId,
                                                                                     @RequestParam(value = "nameFlag", required = false) Boolean nameFlag);

    @PostMapping("/updateReadApi")
    JsonResult<Void> updateReadApi(@RequestParam("alarmId") String alarmId);

    @PostMapping("/getAllByPageForApi")
    JsonResult<List<CarAlarm>> getAllByPageForApi(@RequestBody RemoteAlarmReqDto params);

    @PostMapping("/updateOldForApi")
    JsonResult<Void> updateOldForApi(@RequestParam("alarmIds") String alarmIds);

    @GetMapping("/transAlarmTypeFeign")
    JsonResult<String> transAlarmTypeFeign(
            @RequestParam("alarm") String alarm,
            @RequestParam("lang") String lang);

    @GetMapping("/getCarAlarmByJsonAlarmIds")
    JsonResult<List<RemoteCarAlarmVo>> getCarAlarmByAlarmIds (@RequestParam("alarmIds") String alarmIds);

    @GetMapping("/getOneNotReadForApi")
    JsonResult<RemoteCarAlarm> getOneNotReadForApi (@RequestParam("fkId") Long fkId, @RequestParam("fkType") Integer fkType);
}
