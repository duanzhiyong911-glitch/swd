package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundQueryDto;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundUpdateDto;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteClientUserCarBoundService.PATH)
public interface RemoteClientUserCarBoundService {

    String PATH = "/toClient/userCarBound";

    @GetMapping("/getCarIdsByUserId")
    JsonResult<List<Long>> getCarIdsByUserId(@RequestParam("userId") Long userId);

    @GetMapping("/getBoundUserIdByCarId")
    JsonResult<Long> getBoundUserIdByCarId(@RequestParam("carId") Long carId);

    @PostMapping("/batchUpdate")
    JsonResult<Integer> batchUpdate(@RequestBody RemoteClientUserCarBoundUpdateDto updateDto);

    @PostMapping("/getBoundList")
    JsonResult<List<RemoteClientUserCarBoundVo>> getBoundList(@RequestBody RemoteClientUserCarBoundQueryDto queryDto);

}
