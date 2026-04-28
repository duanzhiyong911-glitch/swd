package com.swd.ljdw.api.feign.multimedia;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.multimedia.openapi.RemotePullUrlVO;
import com.swd.ljdw.api.pojo.multimedia.openapi.RemoteVideoStartPullDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceName.MULTIMEDIA_SERVICE, path = RemoteOpenVideoService.PATH)
public interface RemoteOpenVideoService {

    String PATH = "/realVideo";

    @PostMapping("/startPullApi")
    JsonResult<RemotePullUrlVO> startPullApi(@RequestBody RemoteVideoStartPullDto remoteVideoStartPullDto);

}
