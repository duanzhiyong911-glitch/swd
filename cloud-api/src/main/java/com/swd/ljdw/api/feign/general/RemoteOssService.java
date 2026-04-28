package com.swd.ljdw.api.feign.general;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.GENERAL_SERVICE, path = RemoteOssService.PATH)
public interface RemoteOssService {
    String PATH = "/common";

    @GetMapping("/getUrl")
    JsonResult<String> getUrl(@RequestParam("imagePath") String imagePath);

    @GetMapping("/listFileUrl")
    JsonResult<List<String>> listFileUrl(@RequestParam("path") String path);


}
