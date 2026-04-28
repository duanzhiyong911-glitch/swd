package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmService;
import com.swd.ljdw.api.feign.alarm.RemoteUserMsgPushService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.service.AlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author LSY
 * @since 2024/11/11
 */
@Service
public class AlarmServiceImpl implements AlarmService  {
    @Autowired
    private RemoteUserMsgPushService remoteUserMsgPushService;
    @Autowired
    private RemoteCarAlarmService remoteCarAlarmService;

    @Override
    public List<Long> getAisimApiEntIdList() {
        JsonResult<List<Long>> jsonResult = remoteUserMsgPushService.getAisimApiEntIdList();
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public Integer getPowerOffAndDismantleCount(Long entId, Long carId) {
        JsonResult<Integer> jsonResult = remoteCarAlarmService.getPowerOffAndDismantleCount(entId, carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }
}
