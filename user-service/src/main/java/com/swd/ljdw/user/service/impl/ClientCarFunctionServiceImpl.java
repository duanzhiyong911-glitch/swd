package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteClientCarFunctionService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientCarFunctionVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.convertor.ClientCarFunctionConvertor;
import com.swd.ljdw.user.entity.pojo.ToClientCarFunction;
import com.swd.ljdw.user.service.ClientCarFunctionService;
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
    public ToClientCarFunction getCarFunctionByCarIdAndFuncId(Long deviceId, Long funcId) {
        JsonResult<RemoteClientCarFunctionVo> jsonResult = remoteClientCarFunctionService.getCarFunctionByCarIdAndFuncId(deviceId, funcId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientCarFunctionConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }


}
