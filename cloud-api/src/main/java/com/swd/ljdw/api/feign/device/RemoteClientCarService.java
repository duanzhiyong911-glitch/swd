package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteClientCarService.PATH)
public interface RemoteClientCarService {

    String PATH = "/toClient/car";



    @GetMapping("/selectCarService")
    JsonResult<Void> selectCarService(String time);

}
