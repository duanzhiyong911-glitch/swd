package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.enterprise.EntCountResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 11:13
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarBatchService.PATH)
public interface RemoteCarBatchService {

    String PATH = "/car/batch";

    /**
     * 删除续订批次
     *
     * @param carBatchId
     * @return RemoteCarResDto
     */
    @GetMapping(value = "/deleteCarPrefillBatch")
    JsonResult<Void> deleteCarPrefillBatch(@RequestParam("carBatchId") Long carBatchId);

    @GetMapping(value = "/deleteCarPreUpgradeBatch")
    JsonResult<Void> deleteCarPreUpgradeBatch(@RequestParam("carBatchId") Long carBatchId);

}
