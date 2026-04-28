package com.swd.ljdw.user.service.cocr.impl;

import com.swd.ljdw.api.feign.alarm.RemoteCarFenceBoundService;
import com.swd.ljdw.api.pojo.alarm.CarFenceStaDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.service.cocr.CarFenceBoundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class CarFenceBoundServiceImpl implements CarFenceBoundService {

    @Autowired
    private RemoteCarFenceBoundService remoteCarFenceBoundService;

    @Override
    public List<CarFenceStaDto> groupByCarFenceId(List<Long> carFenceIds) {
        JsonResult<List<CarFenceStaDto>> jsonResult = remoteCarFenceBoundService.groupByCarFenceId(carFenceIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
