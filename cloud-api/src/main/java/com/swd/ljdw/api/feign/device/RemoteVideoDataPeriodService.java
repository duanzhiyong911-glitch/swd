package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteVideoPeriodRenewReqDto;
import com.swd.ljdw.api.pojo.device.RemoteVideoPeriodReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author 20438
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteVideoDataPeriodService.PATH)
public interface RemoteVideoDataPeriodService {

    String PATH = "/videoPeriod";

    /**
     * 处理视频Pro设备的流量周期
     *
     * @param videoPeriodReqDto 处理视频Pro设备的流量周期入参
     */
    @GetMapping(value = "/handleVideoVersionCar")
    JsonResult<Void> handleVideoVersionCar(@RequestBody RemoteVideoPeriodReqDto videoPeriodReqDto);

    /**
     * 处理视频Pro设备的流量周期
     *
     * @param videoPeriodRenewReqDto 处理视频Pro设备的流量周期续费入参
     */
    @GetMapping(value = "/handleVideoVersionCarRenew")
    JsonResult<Void> handleVideoVersionCarRenew(@RequestBody RemoteVideoPeriodRenewReqDto videoPeriodRenewReqDto);

}

