package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.CarStatusDto;
import com.swd.ljdw.api.pojo.device.CarStatusResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/23 10:55
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarStatusService.PATH)
public interface RemoteCarStatusService {

    String PATH = "/carStatus";

    /**
     * 根据carId批量获取
     *
     * @param targetCarIds 车辆ids
     * @param mapType      地图类型
     * @return JsonResult<List < CarStatusResDto>>
     */
    @PostMapping("/getStatusByCarIds")
    JsonResult<List<CarStatusResDto>> getStatusByCarIds(@RequestParam("targetCarIds") List<Long> targetCarIds, @RequestParam("mapType") Integer mapType);

    /**
     * 根据carId批量获取
     *
     * @param targerUserId 车辆ids
     * @param mapType      地图类型
     * @return JsonResult<List < CarStatusResDto>>
     */
    @GetMapping("/getOpenCarStatusByUserId")
    JsonResult<List<CarStatusDto>> getOpenCarStatusByUserId(@RequestParam("targerUserId") Long targerUserId,
                                               @RequestParam("mapType") Integer mapType);

    @GetMapping("/getStatusByGroupId")
    JsonResult<List<CarStatusDto>> getStatusByGroupId(@RequestParam("targetEntId")Long targetEntId,
                                                      @RequestParam("groupId") Long groupId,
                                                      @RequestParam("mapType") Integer mapType);
}
