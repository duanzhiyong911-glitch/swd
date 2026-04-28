//package com.swd.ljdw.user.feign;
//
//import com.swd.ljdw.commons.result.JsonResult;
//import com.swd.ljdw.user.entity.dto.feign.TestPaySaveReqDto;
//import com.swd.ljdw.user.entity.dto.feign.TestPaySaveResDto;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//
///**
// * 支付中心feign调用
// * @author ivanhuang
// */
//@FeignClient(name = "pay-center", path = "/testpay")
//public interface PayServiceFeign {
//
//    @PostMapping()
//    JsonResult<TestPaySaveResDto> save(@RequestBody TestPaySaveReqDto testPaySaveReqDto);
//
//}
