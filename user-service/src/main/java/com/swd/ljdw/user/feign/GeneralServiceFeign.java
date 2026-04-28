//package com.swd.ljdw.user.feign;
//
//import com.swd.ljdw.commons.result.JsonResult;
//import com.swd.ljdw.user.entity.dto.feign.TestGeneralSaveReqDto;
//import com.swd.ljdw.user.entity.dto.feign.TestGeneralSaveResDto;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//
///**
// * 通用服务feign调用
// * @author ivanhuang
// */
//@FeignClient(name = "general-service", path = "/testgeneral")
//public interface GeneralServiceFeign {
//
//    @PostMapping()
//    JsonResult<TestGeneralSaveResDto> save(@RequestBody TestGeneralSaveReqDto testGeneralSaveReqDto);
//
//}
