package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteClientFunctionServerTimeService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionServerTimeVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.convertor.ClientFunctionServerTimeConvertor;
import com.swd.ljdw.location.entity.po.ClientFunctionServerTime;
import com.swd.ljdw.location.feign.service.ClientFunctionServerTimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientFunctionServerTimeServiceImpl implements ClientFunctionServerTimeService {

    @Autowired
    private RemoteClientFunctionServerTimeService remoteClientFunctionServerTimeService;

    @Override
    public List<ClientFunctionServerTime> selectByDeviceId(Long deviceId, Long funcId) {
        JsonResult<List<RemoteClientFunctionServerTimeVo>> jsonResult = remoteClientFunctionServerTimeService.selectByDeviceId(deviceId, funcId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientFunctionServerTimeConvertor.INSTANCE::remoteVoListToPoList)
                .orElse(null);
    }

}
