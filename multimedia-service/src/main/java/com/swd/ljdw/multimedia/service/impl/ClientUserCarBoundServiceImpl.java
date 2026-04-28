package com.swd.ljdw.multimedia.service.impl;

import com.swd.ljdw.api.feign.device.RemoteClientUserCarBoundService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.service.ClientUserCarBoundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientUserCarBoundServiceImpl implements ClientUserCarBoundService {

    @Autowired
    private RemoteClientUserCarBoundService remoteClientUserCarBoundService;

    @Override
    public Long getBoundUserIdByCarId(Long carId) {
        JsonResult<Long> jsonResult = remoteClientUserCarBoundService.getBoundUserIdByCarId(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }


}
