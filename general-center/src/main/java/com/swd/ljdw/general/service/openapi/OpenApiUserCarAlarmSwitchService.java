package com.swd.ljdw.general.service.openapi;

import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitch;
import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitchVo;
import com.swd.ljdw.commons.result.JsonResult;

import java.util.List;

/**
 * @Description OpenApiCarService
 * @Author wangyi
 * @Date 2025-02-14
 */
public interface OpenApiUserCarAlarmSwitchService {


    JsonResult<List<UserCarAlarmSwitchVo>> getByUserId(String token, Long userId);

    JsonResult<List<UserCarAlarmSwitchVo>> getAllByUserId(String token, Long userId);

    JsonResult<Void> addOrUpdate(String token, UserCarAlarmSwitch userCarAlarmSwitch);

    JsonResult<Void> addOrUpdateBatch(String token, Long userId, String openTypes, String closeTypes);
}
