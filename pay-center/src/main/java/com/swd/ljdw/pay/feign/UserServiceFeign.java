//package com.swd.ljdw.pay.feign;
//
//import com.swd.ljdw.commons.result.JsonResult;
//import com.swd.ljdw.pay.entity.dto.feign.TestUserPageMultiTableResDto;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import java.util.List;
//import java.util.Map;
//
///**
// * 用户服务feign调用
// * @author ivanhuang
// */
//@FeignClient(name = "user-service", path = "/testuser")
//public interface UserServiceFeign {
//
//    @GetMapping(value = "/list")
//    public JsonResult<List<TestUserPageMultiTableResDto>> pageMultiTable(@RequestParam Map<String, Object> params);
//
//}
