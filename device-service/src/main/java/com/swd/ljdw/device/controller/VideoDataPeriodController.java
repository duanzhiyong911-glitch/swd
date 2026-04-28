package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteVideoDataPeriodService;
import com.swd.ljdw.api.pojo.device.RemoteVideoPeriodRenewReqDto;
import com.swd.ljdw.api.pojo.device.RemoteVideoPeriodReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.service.VideoDataPeriodService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author 20438
 */
@Api("视频流量周期")
@RestController
@RequestMapping(RemoteVideoDataPeriodService.PATH)
public class VideoDataPeriodController implements RemoteVideoDataPeriodService {

    @Autowired
    private VideoDataPeriodService videoDataPeriodService;

    @Override
    public JsonResult<Void> handleVideoVersionCar(@RequestBody RemoteVideoPeriodReqDto videoPeriodReqDto) {
        videoDataPeriodService.handleVideoVersionCar(videoPeriodReqDto.getCarIds(), videoPeriodReqDto.getVersionId(), videoPeriodReqDto.getLifetime());
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> handleVideoVersionCarRenew(@RequestBody RemoteVideoPeriodRenewReqDto videoPeriodRenewReqDto) {
        videoDataPeriodService.handleVideoVersionCarRenew(videoPeriodRenewReqDto.getCarDtoList(), videoPeriodRenewReqDto.getLifetime());
        return JsonResponseUtil.succ();
    }
}
