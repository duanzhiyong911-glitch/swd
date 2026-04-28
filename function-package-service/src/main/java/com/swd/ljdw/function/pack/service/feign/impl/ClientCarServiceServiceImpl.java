package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteClientCarServiceService;
import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceUpdateDto;
import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.convertor.ClientCarServiceConvertor;
import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarServiceVo;
import com.swd.ljdw.function.pack.service.feign.ClientCarServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientCarServiceServiceImpl implements ClientCarServiceService {

    @Autowired
    private RemoteClientCarServiceService remoteClientCarServiceService;

    @Override
    public ToClientCarServiceVo getByCarId(Long carId) {
        JsonResult<RemoteClientCarServiceVo> jsonResult = remoteClientCarServiceService.getByCarId(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientCarServiceConvertor.INSTANCE::remoteVoToVo)
                .orElse(null);
    }

    @Override
    public void updateExpTime(Long carId, Date expTime) {
        remoteClientCarServiceService.updateExpTime(new RemoteClientCarServiceUpdateDto(carId, expTime));
    }

    @Override
    public void updateCarServiceInfo(Long carId) {
        remoteClientCarServiceService.updateCarServiceInfo(new RemoteClientCarServiceUpdateDto(carId));
    }


}
