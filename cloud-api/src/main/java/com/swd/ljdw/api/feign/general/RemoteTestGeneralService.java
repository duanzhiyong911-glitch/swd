package com.swd.ljdw.api.feign.general;

import com.swd.ljdw.api.constant.ServiceName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @Description RemoteTestGeneralService
 * @Author wangyi
 * @Date 2024-12-05
 */
@FeignClient(name = ServiceName.GENERAL_SERVICE, path = RemoteTestGeneralService.PATH)
public interface RemoteTestGeneralService {
    String PATH = "/testgeneral";
    
    @GetMapping("/testSeata")
    void testSeata();
}
