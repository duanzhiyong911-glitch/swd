package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 16:03
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteMachineTypeService.PATH)
public interface RemoteMachineTypeService {

    String PATH = "/machineType";

    /**
     * 根据设备类型id查询信息
     * @param machineTypeId 设备类型id
     * @return RemoteMachineTypeResDto
     */
    @GetMapping(value = "/getByIdWithoutBuzType")
    JsonResult<RemoteMachineTypeResDto> getByIdWithoutBuzType(@RequestParam("machineTypeId") Integer machineTypeId);

    /**
     * 获取所有告警类型
     *
     * @return com.swd.ljdw.commons.result.JsonResult<List<RemoteMachineTypeResDto>>
     */
    @GetMapping("/getAll")
    JsonResult<List<RemoteMachineTypeResDto>> getAll();

    /**
     * 根据buzType所有告警类型
     *
     * @return com.swd.ljdw.commons.result.JsonResult<List<RemoteMachineTypeResDto>>
     */
    @GetMapping("/getAllByBuzType")
    JsonResult<List<RemoteMachineTypeResDto>> getAllByBuzType(@RequestParam("buzType") Integer buzType);

}
