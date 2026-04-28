package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientOrderPackFuncRuleLogVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteClientOrderPackFuncRuleLogService.PATH)
public interface RemoteClientOrderPackFuncRuleLogService {

    String PATH = "/client/functionRuleLog";

    @GetMapping("/selectByPackIdAndFuncId")
    JsonResult<RemoteClientOrderPackFuncRuleLogVo> selectByPackIdAndFuncId(@RequestParam("packLogId") Long packLogId,
                                                                           @RequestParam("funcId") Long funcId);

}
