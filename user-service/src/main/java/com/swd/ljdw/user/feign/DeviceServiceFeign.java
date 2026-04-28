package com.swd.ljdw.user.feign;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.dto.feign.TestDevicePageMultiTableResDto;
import com.swd.ljdw.user.entity.dto.feign.TestDeviceSaveReqDto;
import com.swd.ljdw.user.entity.dto.feign.TestDeviceSaveResDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Map;

/**
 * 设备服务feign调用
 * @author ivanhuang
 */
@FeignClient(name = "device-service", path = "/testdevice")
public interface DeviceServiceFeign {

    @GetMapping(value = "/list")
    JsonResult<List<TestDevicePageMultiTableResDto>> pageMultiTable(@RequestParam Map<String, Object> params);

    @PostMapping()
    JsonResult<TestDeviceSaveResDto> save(@RequestBody TestDeviceSaveReqDto testDeviceSaveReqDto);

}
