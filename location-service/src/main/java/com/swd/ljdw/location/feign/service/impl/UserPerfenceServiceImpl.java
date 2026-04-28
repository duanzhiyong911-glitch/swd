package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.user.RemoteUserPerfenceService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.convertor.UserConvertor;
import com.swd.ljdw.location.feign.service.UserPerfenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class UserPerfenceServiceImpl implements UserPerfenceService {

    @Autowired
    private RemoteUserPerfenceService remoteUserPerfenceService;

    @Override
    public RemoteUserperfenceDto queryByUserIdAndPerfenceId(Long userId, Long perfenceId) {
        JsonResult<RemoteUserperfenceDto> jsonResult = remoteUserPerfenceService.queryByUserIdAndPerfenceId(userId, perfenceId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData).orElse(null);
    }
}
