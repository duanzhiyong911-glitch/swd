package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author 20438
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteCustomAppService.PATH)
public interface RemoteCustomAppService {

    String PATH = "/customApp";


    @GetMapping(value = "/getAppDomainName")
    JsonResult<String> getAppDomainName(@RequestParam("entId") Long entId);

}
