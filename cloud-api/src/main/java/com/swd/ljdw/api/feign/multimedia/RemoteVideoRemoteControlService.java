package com.swd.ljdw.api.feign.multimedia;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.multimedia.openapi.RemoteVideoList;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.MULTIMEDIA_SERVICE, path = RemoteVideoRemoteControlService.PATH)
public interface RemoteVideoRemoteControlService {

    String PATH = "/remoteControl";

    @PostMapping("/getVideoListResApi")
    JsonResult<RemoteVideoList> getVideoListResApi(@RequestParam("serNO") String serNO,
                                                   @RequestParam("startTime") String startTime,
                                                   @RequestParam("endTime") String endTime,
                                                   Integer timeZoneSecond);

}
