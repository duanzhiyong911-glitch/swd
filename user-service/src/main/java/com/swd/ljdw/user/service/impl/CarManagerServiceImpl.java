package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarManagerService;
import com.swd.ljdw.api.pojo.device.MutiError;
import com.swd.ljdw.api.pojo.device.RemoteCarAddReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarTransferReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.service.CarManagerService;
import com.swd.ljdw.user.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("carManagerService")
public class CarManagerServiceImpl implements CarManagerService {

    @Autowired
    private RemoteCarManagerService remoteCarManagerService;

//    @Override
//    public List<MutiError> addBatch(RemoteCarAddReqDto remoteCarAddReqDto) {
//        JsonResult<List<MutiError>> jsonResult = remoteCarManagerService.addBatch(remoteCarAddReqDto);
//        return Optional.ofNullable(jsonResult)
//                .map(JsonResult::getData)
//                .orElse(null);
//    }

    @Override
    public void transferBatchFeign(User user, Long targetUserId, List<Long> carIds) {
        RemoteCarTransferReqDto reqDto = new RemoteCarTransferReqDto(BeanUtil.copyToEntity(user, com.swd.ljdw.commons.pojo.User.class), targetUserId, carIds);
        remoteCarManagerService.transferBatchFeign(reqDto);
    }

}  