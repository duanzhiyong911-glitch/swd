package com.swd.ljdw.alarm.feign.impl;

import com.swd.ljdw.alarm.feign.CustomAppService;
import com.swd.ljdw.api.feign.user.RemoteCustomAppService;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author 20438
 */
@Service
public class CustomAppServiceImpl implements CustomAppService {

    @Autowired
    private RemoteCustomAppService customAppService;

    @Override
    public String getAppDomainName(Long entId) {
        JsonResult<String> jsonResult = customAppService.getAppDomainName(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
