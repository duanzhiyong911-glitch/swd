package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteSaasFunctionService;
import com.swd.ljdw.api.pojo.function.pack.RemoteFunctionVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.feign.service.SassFunctionFeignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class SassFunctionFeignImpl implements SassFunctionFeignService {

    @Autowired
    private RemoteSaasFunctionService remoteSaasFunctionService;

    @Override
    public Map<String, RemoteFunctionVo> getAvailableFuncByLoginFeign(TokenUser tokenUser) {
        JsonResult<Map<String, RemoteFunctionVo>> jsonResult = remoteSaasFunctionService.getAvailableFuncByLoginFeign(tokenUser);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.NO_FUNCTION_PERMISSION));
    }


}
