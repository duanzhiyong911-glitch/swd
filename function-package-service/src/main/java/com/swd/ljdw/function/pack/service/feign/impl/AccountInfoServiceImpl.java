package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteAccountInfoService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.service.feign.AccountInfoService;
import com.swd.ljdw.user.entity.pojo.profit.RemoteAccountInfoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class AccountInfoServiceImpl implements AccountInfoService {

    @Autowired
    private RemoteAccountInfoService remoteAccountInfoService;

    @Override
    public RemoteAccountInfoDTO getAvailableAccount(Long entId, String currency) {
        JsonResult<RemoteAccountInfoDTO> jsonResult = remoteAccountInfoService.getAvailableAccount(entId, currency);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
