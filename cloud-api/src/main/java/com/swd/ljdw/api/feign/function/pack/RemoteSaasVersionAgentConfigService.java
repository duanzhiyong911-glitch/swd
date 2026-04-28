package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntDeleteReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntUpdateReqDto;
import com.swd.ljdw.api.pojo.function.pack.UpdateChildEntVersionReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author LSY
 * @since 2024/5/28
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteSaasVersionAgentConfigService.PATH)
public interface RemoteSaasVersionAgentConfigService {
    String PATH = "/saas/versionAgentConfig";

    @PostMapping("/updateChildEntVersionConfig")
    JsonResult<Void> updateChildEntVersionConfig(@RequestBody UpdateChildEntVersionReqDto reqDto);

    @GetMapping("/checkSaasVersionAgentConfigExists")
    JsonResult<Boolean> checkSaasVersionAgentConfigExists(@RequestParam("entId") Long entId, @RequestParam("versionId") Long versionId);

    @PostMapping("/updateEnt")
    JsonResult<Void> updateEnt(@RequestBody RemoteEntUpdateReqDto entUpdateReqDto);

    @PostMapping("/deleteEnt")
    JsonResult<Void> deleteEnt(@RequestBody RemoteEntDeleteReqDto entDeleteReqDto);
}
