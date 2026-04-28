package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 18:22
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteExpirePoolService.PATH)
public interface RemoteExpirePoolService {

    String PATH = "/car/expirepool";

    /**
     * 根据车辆id删除到期统计池数据
     * @param carId 车辆id
     * @return Void
     */
    @PostMapping(value = "/deleteById")
    JsonResult<Void> deleteById(@RequestParam("carId") Long carId);

}
