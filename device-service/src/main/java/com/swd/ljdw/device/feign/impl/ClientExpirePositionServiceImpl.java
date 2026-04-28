package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.location.RemoteClientExpirePositionService;
import com.swd.ljdw.api.pojo.location.position.RemoteClientExpirePositionVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.ClientExpirePositionConvertor;
import com.swd.ljdw.device.entity.pojo.ClientExpirePosition;
import com.swd.ljdw.device.feign.ClientExpirePositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientExpirePositionServiceImpl implements ClientExpirePositionService {

    @Autowired
    private RemoteClientExpirePositionService remoteClientExpirePositionService;

    @Override
    public ClientExpirePosition selectByRelateId(Long userRelateId) {
        JsonResult<RemoteClientExpirePositionVo> jsonResult = remoteClientExpirePositionService.selectByRelateId(userRelateId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientExpirePositionConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }

}
