package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.device.RemoteClientUserCarBoundService;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundQueryDto;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundUpdateDto;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.convertor.ClientUserCarBoundConvertor;
import com.swd.ljdw.user.entity.pojo.ToClientUserCarBound;
import com.swd.ljdw.user.service.ClientUserCarBoundService;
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

    @Override
    public Long getBoundUserIdByCarId(Long carId) {
        JsonResult<Long> jsonResult = remoteClientUserCarBoundService.getBoundUserIdByCarId(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public int batchUpdate(List<Long> boundCarIds, Long userId, Integer isBound, String updateTime) {
        RemoteClientUserCarBoundUpdateDto updateDto = new RemoteClientUserCarBoundUpdateDto();
        updateDto.setBoundCarIds(boundCarIds);
        updateDto.setUserId(userId);
        updateDto.setIsBound(isBound);
        updateDto.setUpdateTime(updateTime);
        JsonResult<Integer> jsonResult = remoteClientUserCarBoundService.batchUpdate(updateDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public List<ToClientUserCarBound> getBoundList(RemoteClientUserCarBoundQueryDto queryDto) {
        JsonResult<List<RemoteClientUserCarBoundVo>> jsonResult = remoteClientUserCarBoundService.getBoundList(queryDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserCarBoundConvertor.INSTANCE::remoteVoListToPoList)
                .orElse(null);
    }

}
