package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionLevelUpdateDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionLevelVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionOverlayUpdateDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientTrackRangeVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteClientFunctionLevelService.PATH)
public interface RemoteClientFunctionLevelService {

    String PATH = "/client/functionLevel";

    @GetMapping("/getTrackUsedDay")
    JsonResult<RemoteClientTrackRangeVo> getTrackUsedDay(@RequestParam("carId") Long carId);

    @GetMapping("/getFuncParamByFuncCode")
    JsonResult<List<RemoteClientFunctionLevelVo>> getFuncParamByFuncCode(@RequestParam("carId") Long carId, @RequestParam("funcId") Long funcId, @RequestParam("time") String time);

    @PostMapping("/updateExpTime")
    JsonResult<Void> updateExpTime(@RequestBody RemoteClientFunctionLevelUpdateDto updateDto);

}
