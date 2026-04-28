//package com.swd.ljdw.api.feign.alarm;
//
//import com.swd.ljdw.api.constant.ServiceName;
//import com.swd.ljdw.api.pojo.alarm.*;
//import com.swd.ljdw.commons.result.JsonResult;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//
//import java.util.List;
//import java.util.Map;
//
///**
// * @author lrk
// * @date 2025/5/22
// */
//@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteVideoMachineAlarmService.PATH)
//public interface RemoteVideoMachineAlarmService {
//
//    String PATH = "/videoMachineAlarm";
//
//    @PostMapping("/getHandleStat")
//    JsonResult<RemoteEventHandleStatDto> getHandleStat(@RequestBody RemoteEventHandleStatReq statReq);
//
//    @PostMapping("/getAlarmTypeCount")
//    JsonResult<List<RemoteAlarmInfoDto>> getAlarmTypeCount(@RequestBody RemoteAlarmTypeCountReq countReq);
//
//    @PostMapping("/getUnsolvedAlarmPage")
//    JsonResult<RemoteVideoMachineAlarmPageDto> getUnsolvedAlarmPage(@RequestBody RemoteVideoMachineAlarmReq alarmReq);
//
//    @PostMapping("/countGroupByAlarmType")
//    JsonResult<Map<Integer, Integer>> countGroupByAlarmType(@RequestBody RemoteVideoMachineAlarmReq alarmReq);
//
////    @PostMapping("/getPage")
////    JsonResult<RemoteVideoMachineAlarmPageDto> getPage(@RequestBody RemoteVideoMachineAlarmReq alarmReq);
//
//    @PostMapping("/getByCarIdAndAlarmId")
//    JsonResult<RemoteVideoMachineAlarmDto> getByCarIdAndAlarmId(@RequestBody RemoteVideoMachineAlarmReq alarmReq);
//
//    @PostMapping("/getLastHandleByCarIdAndAlarmId")
//    JsonResult<RemoteVideoMachineAlarmLogDto> getLastHandleByCarIdAndAlarmId(@RequestBody RemoteVideoMachineAlarmReq alarmReq);
//
//    @PostMapping("/existResolved")
//    JsonResult<Boolean> existResolved(@RequestBody RemoteVideoMachineAlarmReq alarmReq);
//
//    @PostMapping("/handleEvent")
//    JsonResult<Void> handleEvent(@RequestBody RemoteVideoMachineAlarmReq alarmReq);
//
//    @PostMapping("/getAlarms")
//    JsonResult<List<RemoteVideoMachineAlarmDto>> getAlarms(@RequestBody RemoteVideoMachineAlarmReq alarmReq);
//
//    @PostMapping("/getLogByCarIdAndAlarmId")
//    JsonResult<List<RemoteVideoMachineAlarmLogDto>> getLogByCarIdAndAlarmId(@RequestBody RemoteVideoMachineAlarmLogReq alarmReq);
//
//}
