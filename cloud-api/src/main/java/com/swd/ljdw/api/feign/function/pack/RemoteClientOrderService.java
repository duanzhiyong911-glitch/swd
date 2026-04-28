package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientOrderVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteClientOrderService.PATH)
public interface RemoteClientOrderService {

    String PATH = "/toClient/order";

    @GetMapping("/getTryOutOrder")
    JsonResult<RemoteClientOrderVo> getTryOutOrder(@RequestParam("carId") Long carId);

}
