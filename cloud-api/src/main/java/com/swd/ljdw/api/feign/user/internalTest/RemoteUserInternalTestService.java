package com.swd.ljdw.api.feign.user.internalTest;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.feign.user.RemoteAccountInfoService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author huangjd
 * @date 2024/7/24 17:13
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteUserInternalTestService.PATH)
public interface RemoteUserInternalTestService {
    String PATH = "/internal-test";

    @PostMapping("/orderProfit")
    JsonResult testOrderProfit(@RequestParam("respMsg") String respMsg);
}
