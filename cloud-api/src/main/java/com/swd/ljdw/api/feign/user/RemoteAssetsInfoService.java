package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.assets.AssetsInfoResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteAssetsInfoService.PATH)
public interface RemoteAssetsInfoService {

    String PATH = "/assetsInfo";

    /**
     * 获取资产信息
     * @param imei imei号
     * @return AssetsInfoResDto
     */
    @GetMapping("/getAssetsInfo")
    JsonResult<AssetsInfoResDto> getAssetsInfo(@RequestParam("imei") String imei);

}
