package com.swd.ljdw.api.feign.location;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceReq;
import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Description RemotePositionProxyService
 * @Author wangyi
 * @Date 2025-02-17
 */
@FeignClient(name = ServiceName.LOCATION_SERVICE, path = RemotePositionService.PATH)
public interface RemotePositionProxyService {
    
    @PostMapping("/queryHistoryExportFeign")
    Response queryHistoryExportFeign(@RequestBody RemoteHistoryTraceReq historyTraceReq);
}
