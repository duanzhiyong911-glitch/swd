package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteClientFunctionAddService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionAddVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.convertor.ClientFunctionAddConvertor;
import com.swd.ljdw.user.entity.pojo.ClientFunctionAdd;
import com.swd.ljdw.user.service.ClientFunctionAddService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientFunctionAddServiceImpl implements ClientFunctionAddService {

    @Autowired
    private RemoteClientFunctionAddService remoteClientFunctionAddService;

    @Override
    public List<ClientFunctionAdd> selectFuncList(Long carId, Long funcId) {
        JsonResult<List<RemoteClientFunctionAddVo>> jsonResult = remoteClientFunctionAddService.selectFuncList(carId, funcId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientFunctionAddConvertor.INSTANCE::remoteVoListToPoList)
                .orElse(null);
    }

}
