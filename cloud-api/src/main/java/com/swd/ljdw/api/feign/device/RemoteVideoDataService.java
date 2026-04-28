package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteVideoDataDetailDto;
import com.swd.ljdw.api.pojo.device.RemoteVideoDataStatReq;
import com.swd.ljdw.api.pojo.multimedia.RemoteVideoDataUsageQueryReq;
import com.swd.ljdw.api.pojo.multimedia.RemoteVideoDataUsageVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lrk
 * @date 2025/5/30
 */
@FeignClient(value = ServiceName.DEVICE_SERVICE, path = RemoteVideoDataService.PATH)
public interface RemoteVideoDataService {

    String PATH = "/data";

    @PostMapping("/queryMachineDataUsage")
    JsonResult<List<RemoteVideoDataUsageVo>> queryMachineDataUsage(@RequestBody @NotNull RemoteVideoDataUsageQueryReq queryReq);

    @PostMapping("/saveDetail")
    JsonResult<Void> saveDetail(@RequestBody @NotNull RemoteVideoDataDetailDto detailDto);

    @PostMapping("/statDayMonth")
    JsonResult<Void> statDayMonth(@RequestBody @NotNull RemoteVideoDataStatReq statReq);

}
