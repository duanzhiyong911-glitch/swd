package com.swd.ljdw.pay.feign.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteSaasPaymentService;
import com.swd.ljdw.api.pojo.function.pack.RemoteCallbackDTO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.pay.feign.FunctionPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class FunctionPackageServiceImpl implements FunctionPackageService {

    @Autowired
    private RemoteSaasPaymentService remoteSaasPaymentService;

    @Override
    public String callback(String param) {
        RemoteCallbackDTO remoteCallbackDTO = new RemoteCallbackDTO();
        remoteCallbackDTO.setParam(param);
        JsonResult<String> jsonResult = remoteSaasPaymentService.callback(remoteCallbackDTO);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }


}
