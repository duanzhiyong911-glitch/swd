package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteClientCarFunctionService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientCarFunctionVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.ClientCarFunctionConvertor;
import com.swd.ljdw.device.entity.pojo.ClientCarFunctionDto;
import com.swd.ljdw.device.feign.ClientCarFunctionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientCarFunctionServiceImpl implements ClientCarFunctionService {

    @Autowired
    private RemoteClientCarFunctionService remoteClientCarFunctionService;

    @Override
    public ClientCarFunctionDto selectUnionServerTime(Long deviceId, Long funcId) {
        JsonResult<RemoteClientCarFunctionVo> jsonResult = remoteClientCarFunctionService.selectUnionServerTime(deviceId, funcId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientCarFunctionConvertor.INSTANCE::remoteVoToDto)
                .orElse(null);
    }

}
