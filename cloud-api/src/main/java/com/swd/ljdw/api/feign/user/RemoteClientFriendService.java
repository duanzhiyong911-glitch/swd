package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteClientFriendService.PATH)
public interface RemoteClientFriendService {

    String PATH = "/friend";

    @GetMapping("/getInitiativeRelateFriends")
    JsonResult<Long> getInitiativeRelateFriends(@RequestParam("userId") Long userId);

    @GetMapping("/getTotalRelateCount")
    JsonResult<Long> getTotalRelateCount(@RequestParam("userId") Long userId);

    @GetMapping("/countValidFriends")
    JsonResult<Long> countValidFriends(@RequestParam("userId") Long userId);

    @GetMapping("/countFailureFriends")
    JsonResult<Long> countFailureFriends(@RequestParam("userId") Long userId);


}
