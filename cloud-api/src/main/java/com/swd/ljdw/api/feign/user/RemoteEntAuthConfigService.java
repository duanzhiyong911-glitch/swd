package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntAuthConfigResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author LSY
 * @since 2024/10/30
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteEntAuthConfigService.PATH)
public interface RemoteEntAuthConfigService {
    String PATH = "/entAuthConfig";

    @GetMapping("/getByEntId")
    JsonResult<RemoteEntAuthConfigResDto> getByEntId(@RequestParam("entId") Long entId);
}
