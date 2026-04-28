package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteClientUserRelateService;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteClientUserRelateVo;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteRelateIdListDto;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteRelateIdListVo;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteUserIdListDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.convertor.ClientUserRelateConvertor;
import com.swd.ljdw.function.pack.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.function.pack.service.feign.ClientUserRelateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientUserRelateServiceImpl implements ClientUserRelateService {

    @Autowired
    private RemoteClientUserRelateService remoteClientUserRelateService;

    @Override
    public ClientUserRelate selectByCarId(Long carId) {
        JsonResult<RemoteClientUserRelateVo> jsonResult = remoteClientUserRelateService.selectByCarId(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserRelateConvertor.INSTANCE::voToPo)
                .orElse(null);
    }

    @Override
    public ClientUserRelate selectUserIdByDeviceId(Long deviceId) {
        JsonResult<RemoteClientUserRelateVo> jsonResult = remoteClientUserRelateService.selectUserIdByDeviceId(deviceId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserRelateConvertor.INSTANCE::voToPo)
                .orElse(null);
    }

    @Override
    public List<Long> selectAllRelateIdByUserId(Long userId) {
        JsonResult<RemoteRelateIdListVo> jsonResult = remoteClientUserRelateService.selectAllRelateIdByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteRelateIdListVo::getRelateIds)
                .orElse(null);
    }

    @Override
    public int updateEffectiveness(List<Long> list, Integer status) {
        RemoteRelateIdListDto dto = new RemoteRelateIdListDto(list, status);
        JsonResult<Integer> jsonResult = remoteClientUserRelateService.updateEffectiveness(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public ClientUserRelate selectByUserIdAndTargetUserId(Long userId, Long targetUserId) {
        JsonResult<RemoteClientUserRelateVo> jsonResult = remoteClientUserRelateService.selectByUserIdAndTargetUserId(userId, targetUserId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserRelateConvertor.INSTANCE::voToPo)
                .orElse(null);
    }

    @Override
    public List<ClientUserRelate> selectFriendRelate(List<Long> lapseUserIdList) {
        RemoteUserIdListDto dto = new RemoteUserIdListDto(lapseUserIdList);
        JsonResult<List<RemoteClientUserRelateVo>> jsonResult = remoteClientUserRelateService.selectFriendRelate(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserRelateConvertor.INSTANCE::voListToPoList)
                .orElse(null);
    }

    @Override
    public List<ClientUserRelate> getEffectiveRelate() {
        JsonResult<List<RemoteClientUserRelateVo>> jsonResult = remoteClientUserRelateService.getEffectiveRelate();
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserRelateConvertor.INSTANCE::voListToPoList)
                .orElse(null);
    }

}
