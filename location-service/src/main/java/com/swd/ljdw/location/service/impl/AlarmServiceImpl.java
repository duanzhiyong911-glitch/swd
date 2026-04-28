package com.swd.ljdw.location.service.impl;

import com.swd.ljdw.api.feign.alarm.RemoteUserMsgPushService;
import com.swd.ljdw.api.pojo.alarm.RemoteAisimApiResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.service.AlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author LSY
 * @since 2024/11/12
 */
@Service
public class AlarmServiceImpl implements AlarmService {
    @Autowired
    private RemoteUserMsgPushService remoteUserMsgPushService;

    @Override
    public List<RemoteAisimApiResDto> getByEntId(Long entId) {
        JsonResult<List<RemoteAisimApiResDto>> jsonResult = remoteUserMsgPushService.getByEntId(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
}
