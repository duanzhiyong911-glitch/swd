//package com.swd.ljdw.api.feign.location;
//
//import com.swd.ljdw.api.constant.ServiceName;
//import com.swd.ljdw.api.pojo.location.mileage.TodayMileageVo;
//import com.swd.ljdw.api.pojo.location.phone.*;
//import com.swd.ljdw.commons.result.JsonResult;
//import io.swagger.annotations.ApiImplicitParam;
//import io.swagger.annotations.ApiImplicitParams;
//import io.swagger.annotations.ApiOperation;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestParam;
//
//@FeignClient(name = ServiceName.LOCATION_SERVICE, path = RemotePhoneStatisticsService.PATH)
//public interface RemotePhoneStatisticsService {
//    String PATH = "/phone/statistics";
//
//    @ApiOperation("手机设备-行程记录（1.4.0）")
//    @PostMapping("/routeSta")
//    JsonResult<PhoneRouteStaVO> routeSta(@RequestBody PhoneStaDTO params);
//
//    @ApiOperation("手机设备-停留统计（1.4.0）")
//    @PostMapping("/stopSta")
//    JsonResult<PhoneStopStaVO> stopSta(@RequestBody PhoneStaDTO params);
//
//    @ApiOperation("手机设备-移动统计（1.4.0）")
//    @PostMapping("/moveSta")
//    JsonResult<PhoneMoveStaVO> moveSta(@RequestBody PhoneStaDTO params);
//
//    @ApiOperation("手机设备-数据总览（1.4.0）")
//    @PostMapping("/dataOverview")
//    JsonResult<PhoneDataOverviewVO> dataOverview(@RequestBody PhoneStaDTO params);
//
//    @ApiOperation("手机设备-获取今日里程")
//    @ApiImplicitParams(value = {
//            @ApiImplicitParam(name = "deviceId", value = "设备id", dataType = "Long"),
//            @ApiImplicitParam(name = "sceneType",value = "应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线"),
//            @ApiImplicitParam(name = "startTime",value = "开始时间(UTC)"),
//            @ApiImplicitParam(name = "endTime",value = "结束时间(UTC)")
//    })
//    @GetMapping("/getTodayMileage")
//    JsonResult<TodayMileageVo> getTodayMileage(@RequestParam(value = "deviceId") Long deviceId, @RequestParam(value = "sceneType") Integer sceneType,
//                                               @RequestParam(value = "startTime") String startTime, @RequestParam(value = "endTime") String endTime);
//}
