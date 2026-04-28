package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteCarOilResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarOilService.PATH)
public interface RemoteCarOilService {

    String PATH = "/carOil";

    /**
     * 根据车辆id获取油量信息
     * @param carId 车辆id
     * @return RemoteCarOilResDto
     */
    @PostMapping(value = "/getByCarIdFeign")
    JsonResult<RemoteCarOilResDto> getByCarIdFeign(@RequestParam("carId") Long carId);

}