package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteClientUserRelateService;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteClientUserRelateVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.ClientUserRelateConvertor;
import com.swd.ljdw.device.entity.pojo.ClientUserRelate;
import com.swd.ljdw.device.feign.ClientUserRelateService;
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
    public List<ClientUserRelate> getByUserId(Long userId) {
        JsonResult<List<RemoteClientUserRelateVo>> jsonResult = remoteClientUserRelateService.getByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserRelateConvertor.INSTANCE::remoteVoListToPoList)
                .orElse(null);
    }

    @Override
    public ClientUserRelate selectByUserIdAndDeviceId(Long userId, Long deviceId) {
        JsonResult<RemoteClientUserRelateVo> jsonResult = remoteClientUserRelateService.selectByUserIdAndDeviceId(userId, deviceId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserRelateConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }


}
