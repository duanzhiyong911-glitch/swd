package com.swd.ljdw.api.feign.general;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @Description RemoteApiService
 * @Author wangyi
 * @Date 2025-01-02
 */
@FeignClient(name = ServiceName.GENERAL_SERVICE, path = RemoteApiService.PATH)
public interface RemoteApiService {
    String PATH = "/api";
    
    @GetMapping("/taobaoApi")
    @ApiOperation(value = "淘宝api")
    JsonResult<Void> pushTaoBaoPositionMsg();
}
