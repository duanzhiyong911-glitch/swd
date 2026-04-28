package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionServerTimeVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteClientFunctionServerTimeService.PATH)
public interface RemoteClientFunctionServerTimeService {

    String PATH = "/client/functionServerTime";

    @GetMapping("/selectByDeviceId")
    JsonResult<List<RemoteClientFunctionServerTimeVo>> selectByDeviceId(@RequestParam("deviceId") Long deviceId, @RequestParam("funcId") Long funcId);

}
