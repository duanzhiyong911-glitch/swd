package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionAddVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteClientFunctionAddService.PATH)
public interface RemoteClientFunctionAddService {

    String PATH = "/client/functionAdd";

    @GetMapping("/selectFuncList")
    JsonResult<List<RemoteClientFunctionAddVo>> selectFuncList(@RequestParam("carId") Long carId,
                                                               @RequestParam("funcId") Long funcId);

}
