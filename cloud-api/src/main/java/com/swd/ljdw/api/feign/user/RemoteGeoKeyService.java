package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.userdto.GeoKeyDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteGeoKeyService.PATH)
public interface RemoteGeoKeyService {

    String PATH = "/geoKey";

    @GetMapping("/getCustomGeoKey")
    JsonResult<GeoKeyDto> getCustomGeoKey(@RequestParam("entId") Long entId,
                                                 @RequestParam("platformCode") Integer platformCode,
                                                 @RequestParam("addressParsePlatform") Integer addressParsePlatform);
}
