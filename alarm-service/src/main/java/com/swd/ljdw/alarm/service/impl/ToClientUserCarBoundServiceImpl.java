package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.service.ToClientUserCarBoundService;
import com.swd.ljdw.api.feign.device.RemoteClientUserCarBoundService;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ToClientUserCarBoundServiceImpl implements ToClientUserCarBoundService {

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
