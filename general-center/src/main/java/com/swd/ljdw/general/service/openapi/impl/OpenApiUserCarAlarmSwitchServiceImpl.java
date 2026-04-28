package com.swd.ljdw.general.service.openapi.impl;

import com.swd.ljdw.api.feign.alarm.RemoteUserCarAlarmSwitchService;
import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitch;
import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitchVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.service.openapi.OpenApiUserCarAlarmSwitchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
public class OpenApiUserCarAlarmSwitchServiceImpl implements OpenApiUserCarAlarmSwitchService {

    private final RemoteUserCarAlarmSwitchService remoteUserCarAlarmSwitchService;


    @Override
    public JsonResult<List<UserCarAlarmSwitchVo>> getByUserId(String token, Long userId) {
        return remoteUserCarAlarmSwitchService.getByUserIdFeign(userId);
    }

    @Override
    public JsonResult<List<UserCarAlarmSwitchVo>> getAllByUserId(String token, Long userId) {
        return remoteUserCarAlarmSwitchService.getAllByUserId(userId);
    }

    @Override
    public JsonResult<Void> addOrUpdate(String token, UserCarAlarmSwitch userCarAlarmSwitch) {
        return remoteUserCarAlarmSwitchService.addOrUpdateFeign(userCarAlarmSwitch);
    }

    @Override
    public JsonResult<Void> addOrUpdateBatch(String token, Long userId, String openTypes, String closeTypes) {
        return remoteUserCarAlarmSwitchService.addOrUpdateBatchFeign(userId, openTypes, closeTypes);
    }
}
