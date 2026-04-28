package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.pojo.user.cocr.RemoteCustomizeUserCarBoundVo;
import com.swd.ljdw.base.core.config.FeignConfig;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


/**
 * @author 20438
 */
@FeignClient(name = "user-service", path = RemoteCustomizeUserCarBoundService.PATH, configuration = FeignConfig.class)
public interface RemoteCustomizeUserCarBoundService {

    String PATH = "/customer/carBound";

    @GetMapping("/selectListByUserId")
    JsonResult<List<RemoteCustomizeUserCarBoundVo>> selectListByUserId(@RequestParam("userId") Long userId);
}
