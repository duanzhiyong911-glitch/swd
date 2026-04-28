package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteVideoDataPeriodService;
import com.swd.ljdw.api.pojo.device.RemoteVideoPeriodRenewReqDto;
import com.swd.ljdw.api.pojo.device.RemoteVideoPeriodReqDto;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.service.feign.VideoDataPeriodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author 20438
 */
@Service
public class VideoDataPeriodServiceImpl implements VideoDataPeriodService {

    @Autowired
    RemoteVideoDataPeriodService remoteVideoDataPeriodService;

    @Override
    public void handleVideoVersionCar(List<Long> carIds, Long versionId, Integer lifeTime) {
        RemoteVideoPeriodReqDto remoteVideoPeriodReqDto = new RemoteVideoPeriodReqDto(carIds, versionId, lifeTime);
        remoteVideoDataPeriodService.handleVideoVersionCar(remoteVideoPeriodReqDto);
    }

    @Override
    public void handleVideoVersionCarRenew(List<CarDto> carDtoList, Integer lifeTime) {
        RemoteVideoPeriodRenewReqDto remoteVideoPeriodRenewReqDto = new RemoteVideoPeriodRenewReqDto();
        remoteVideoDataPeriodService.handleVideoVersionCarRenew(remoteVideoPeriodRenewReqDto);
    }

}




