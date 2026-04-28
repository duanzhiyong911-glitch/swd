package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteTask;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteTaskService.PATH)
public interface RemoteTaskService {

    String PATH = "/task";

    /**
     * 获取设备状态
     * @param reqDto 搜索设备入参
     * @return List<RemoteTreeCar>
     */
    @PostMapping("/handleTask")
    JsonResult<Void> handleTask(@RequestBody RemoteTask reqDto);

    @GetMapping("/getById")
    JsonResult<RemoteTask> getById(@RequestParam("taskId") Long taskId);
}
