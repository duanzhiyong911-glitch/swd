package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientCarFunctionVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteClientCarFunctionService.PATH)
public interface RemoteClientCarFunctionService {

    String PATH = "/client/carFunction";

    /**
     * 连表查询server_time
     * @param deviceId 设备Id
     * @param funcId 功能id
     * @return RemoteClientCarFunctionVo
     */
    @GetMapping("/selectUnionServerTime")
    JsonResult<RemoteClientCarFunctionVo> selectUnionServerTime(@RequestParam("deviceId") Long deviceId, @RequestParam("funcId") Long funcId);

    @GetMapping("/getCarFunctionByCarIdAndFuncId")
    JsonResult<RemoteClientCarFunctionVo> getCarFunctionByCarIdAndFuncId(@RequestParam("deviceId") Long deviceId, @RequestParam("funcId") Long funcId);

}
