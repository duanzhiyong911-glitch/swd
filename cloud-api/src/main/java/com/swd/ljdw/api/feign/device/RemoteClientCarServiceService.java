package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceUpdateDto;
import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteClientCarServiceService.PATH)
public interface RemoteClientCarServiceService {

    String PATH = "/client/carService";

    @GetMapping("/getByCarId")
    JsonResult<RemoteClientCarServiceVo> getByCarId(@RequestParam("carId") Long carId);

    @PostMapping("/updateExpTime")
    JsonResult<Void> updateExpTime(@RequestBody RemoteClientCarServiceUpdateDto updateDto);

    @PostMapping("/updateCarServiceInfo")
    JsonResult<Void> updateCarServiceInfo(@RequestBody RemoteClientCarServiceUpdateDto updateDto);

}
