//package com.swd.ljdw.user.feign;
//
//import com.swd.ljdw.commons.result.JsonResult;
//import com.swd.ljdw.user.entity.dto.feign.*;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//
///**
// * 设备服务feign调用
// * @author ivanhuang
// */
//@FeignClient(name = "location-service", path = "/testlocation")
//public interface LocationServiceFeign {
//
//    @PostMapping()
//    JsonResult<TestLocationSaveResDto> save(@RequestBody TestLocationSaveReqDto testLocationSaveReqDto);
//
//}
