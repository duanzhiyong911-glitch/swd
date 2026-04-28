package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.alarm.RemoteCarFenceBoundService;
import com.swd.ljdw.api.pojo.alarm.DelBatchAndSynDto;
import com.swd.ljdw.api.pojo.alarm.GetCarFenceIdsByUserIdAndCarIdDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.feign.CarFenceBoundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service("carFenceBoundService")
public class CarFenceBoundServiceImpl implements CarFenceBoundService {

    @Autowired
    private RemoteCarFenceBoundService remoteCarFenceBoundService;

    @Override
    public void delBatchAndSyn(Long carId, List<Long> carFenceIds) {
        DelBatchAndSynDto delDto = new DelBatchAndSynDto();
        delDto.setCarId(carId);
        delDto.setIds(carFenceIds);
        remoteCarFenceBoundService.delBatchAndSyn(delDto);
    }

    @Override
    public List<Long> getCarFenceIdsByUserIdAndCarId(Long userId, Long carId) {
        GetCarFenceIdsByUserIdAndCarIdDto dto = new GetCarFenceIdsByUserIdAndCarIdDto();
        dto.setUserId(userId);
        dto.setCarId(carId);
        JsonResult<List<Long>> jsonResult = remoteCarFenceBoundService.getCarFenceIdsByUserIdAndCarId(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

}
