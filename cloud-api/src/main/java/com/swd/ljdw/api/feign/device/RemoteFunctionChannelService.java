package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 11:13
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteFunctionChannelService.PATH)
public interface RemoteFunctionChannelService {

    String PATH = "/machineFunction";


    @GetMapping(value = "/getLiveVideoChannelConfigByMachineTypeId")
    JsonResult<Integer> getLiveVideoChannelConfigByMachineTypeId(@RequestParam(value = "machineTypeId", required = true) Long machineTypeId);

    @GetMapping(value = "/getVideoPlaybackChannelConfigByMachineTypeId")
    JsonResult<Integer> getVideoPlaybackChannelConfigByMachineTypeId(@RequestParam(value = "machineTypeId", required = true) Long machineTypeId);
}
