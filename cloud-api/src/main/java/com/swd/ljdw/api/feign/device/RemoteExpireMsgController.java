package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author lrk
 * @date 2025/10/22
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = "/expireMsg")
public interface RemoteExpireMsgController {

    @PostMapping("/getExpireMsgListOutStream")
    byte[] getExpireMsgListOutStream(@RequestParam("lang") String lang, @RequestParam("detailId") String detailId);

}
