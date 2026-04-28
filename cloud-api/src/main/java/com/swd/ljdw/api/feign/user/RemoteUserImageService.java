package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteUserImageService.PATH)
public interface RemoteUserImageService {

    String PATH = "/userImage";

    @GetMapping("/getUserImageId")
    JsonResult<String> getUserImageId(@RequestParam("userType") Integer userType, @RequestParam("userId") Long userId);

    @GetMapping("/getUserImageIdRandom")
    JsonResult<List<String>> getUserImageIdRandom(@RequestParam("limitSize") Integer limitSize);

}
