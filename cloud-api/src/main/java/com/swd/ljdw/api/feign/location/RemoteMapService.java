package com.swd.ljdw.api.feign.location;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author LSY
 * @since 2025/2/18
 */
@FeignClient(name = ServiceName.LOCATION_SERVICE, path = RemoteMapService.PATH)
public interface RemoteMapService {
    String PATH = "/map";

    @GetMapping("/getAddressForApi")
    JsonResult<String> getAddressForApi(@RequestParam("lon") Double lon, @RequestParam("lat") Double lat);
}
