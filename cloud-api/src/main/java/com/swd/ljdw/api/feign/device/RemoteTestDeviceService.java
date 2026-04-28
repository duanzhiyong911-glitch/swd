package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 设备服务feign调用
 * @author ivanhuang
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteTestDeviceService.PATH)
public interface RemoteTestDeviceService {

    String PATH = "/testdevice";

    @GetMapping(value = "/list")
    JsonResult<List<TestDevicePageMultiTableResDto>> pageMultiTable(@RequestParam Map<String, Object> params);

    @PostMapping()
    JsonResult<TestDeviceSaveResDto> save(@RequestBody TestDeviceSaveReqDto testDeviceSaveReqDto);

}
