package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteClientUserCarBoundService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.service.feign.ClientUserCarBoundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientUserCarBoundServiceImpl implements ClientUserCarBoundService {

    @Autowired
    private RemoteClientUserCarBoundService remoteClientUserCarBoundService;

    @Override
    public List<Long> getCarIdsByUserId(Long userId) {
        JsonResult<List<Long>> jsonResult = remoteClientUserCarBoundService.getCarIdsByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
