package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.device.RemoteClientCarServiceService;
import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.convertor.ClientCarServiceConvertor;
import com.swd.ljdw.user.entity.pojo.ToClientCarServiceVo;
import com.swd.ljdw.user.service.ClientCarServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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



}
